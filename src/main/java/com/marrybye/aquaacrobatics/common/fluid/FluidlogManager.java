package com.marrybye.aquaacrobatics.common.fluid;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockCake;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockDragonEgg;
import net.minecraft.block.BlockEnchantmentTable;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.BlockPistonMoving;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.BlockReed;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockWall;
import net.minecraft.block.BlockWeb;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;

import com.marrybye.aquaacrobatics.config.ConfigHandler;
import com.marrybye.aquaacrobatics.network.NetworkHandler;
import com.marrybye.aquaacrobatics.network.message.PacketFluidlog;

public final class FluidlogManager {

    private static final String DATA_NAME = "aqua_fluidlog";
    private static final Map<Integer, FluidlogData> CLIENT_DATA = new ConcurrentHashMap<>();
    private static final Set<String> EXTRA_BLOCKS = ConcurrentHashMap.newKeySet();
    private static final Queue<ClientUpdate> CLIENT_UPDATES = new ConcurrentLinkedQueue<>();
    /** Pending flow ticks per dimension, keyed by block key. */
    private static final Map<Integer, Map<Long, Long>> SCHEDULED_TICKS = new ConcurrentHashMap<>();
    private static volatile World lastClientWorld;
    private static volatile boolean extrasParsed;

    private FluidlogManager() {}

    public static void init() {}

    public static void resetExtras() {
        extrasParsed = false;
        EXTRA_BLOCKS.clear();
    }

    public static boolean enabled() {
        return ConfigHandler.fluidlogConfig == null || ConfigHandler.fluidlogConfig.enabled;
    }

    public static FluidlogData getData(World world) {
        if (world.isRemote) {
            if (world != lastClientWorld) {
                synchronized (FluidlogManager.class) {
                    if (world != lastClientWorld) {
                        CLIENT_DATA.clear();
                        lastClientWorld = world;
                    }
                }
            }
            return CLIENT_DATA.computeIfAbsent(world.provider.dimensionId, id -> new FluidlogData(DATA_NAME));
        }
        MapStorage storage = world.mapStorage;
        FluidlogData data = (FluidlogData) storage.loadData(FluidlogData.class, DATA_NAME);
        if (data == null) {
            data = new FluidlogData(DATA_NAME);
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public static boolean isWaterlogged(World world, int x, int y, int z) {
        return enabled() && getData(world).contains(FluidlogData.key(x, y, z));
    }

    /**
     * Drops a water entry without touching the world. Used to discard data left behind by an older save or by a
     * block that no longer exists.
     */
    public static void discardWaterlog(World world, int x, int y, int z) {
        if (!enabled()) return;
        if (getData(world).remove(FluidlogData.key(x, y, z)) && !world.isRemote) {
            sendUpdate(world, x, y, z, -1);
        }
    }

    /**
     * Returns the liquid metadata stored in a waterloggable block, or -1 when the block has no water.
     */
    public static int getWaterLevel(World world, int x, int y, int z) {
        if (world == null || !enabled()) return -1;
        return getData(world).level(FluidlogData.key(x, y, z));
    }

    /**
     * Chunk rendering and entity code usually receive a {@link IBlockAccess}, not a {@link World}.
     */
    public static int getWaterLevel(IBlockAccess access, int x, int y, int z) {
        if (access instanceof World) return getWaterLevel((World) access, x, y, z);
        if (!cpw.mods.fml.relauncher.FMLLaunchHandler.side()
            .isClient()) return -1;
        net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getMinecraft();
        World world = minecraft == null ? null : minecraft.theWorld;
        return world == null ? -1 : getWaterLevel(world, x, y, z);
    }

    /**
     * Liquid metadata of a cell, including water plants and waterlogged blocks.
     */
    public static int getLiquidLevel(IBlockAccess access, int x, int y, int z) {
        if (access == null) return -1;
        Block block = access.getBlock(x, y, z);
        if (block.getMaterial() == Material.water) {
            return block instanceof BlockLiquid ? access.getBlockMetadata(x, y, z) : 0;
        }
        return getWaterLevel(access, x, y, z);
    }

    /**
     * Liquid metadata with falling water collapsed to a source level, as used by the vanilla flow algorithm.
     */
    public static int getEffectiveLiquidLevel(IBlockAccess access, int x, int y, int z) {
        int level = getLiquidLevel(access, x, y, z);
        if (level < 0) return -1;
        return level >= 8 ? 0 : level;
    }

    /**
     * Vanilla {@code BlockLiquid.getFlowVector}, but waterlogged cells count as water blocks with their stored
     * level. Used for the animated flow texture and for the movement of entities in waterlogged blocks.
     */
    public static Vec3 getFlowVector(IBlockAccess access, int x, int y, int z) {
        Vec3 vector = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
        int self = getEffectiveLiquidLevel(access, x, y, z);
        if (self < 0) self = 0;

        for (int side = 0; side < 4; side++) {
            int nx = x;
            int nz = z;
            if (side == 0) nx = x - 1;
            if (side == 1) nz = z - 1;
            if (side == 2) nx = x + 1;
            if (side == 3) nz = z + 1;

            int level = getEffectiveLiquidLevel(access, nx, y, nz);
            if (level < 0) {
                if (!access.getBlock(nx, y, nz)
                    .getMaterial()
                    .blocksMovement()) {
                    int below = getEffectiveLiquidLevel(access, nx, y - 1, nz);
                    if (below >= 0) {
                        int difference = below - (self - 8);
                        vector = vector.addVector((nx - x) * difference, 0.0D, (nz - z) * difference);
                    }
                }
            } else {
                int difference = level - self;
                vector = vector.addVector((nx - x) * difference, 0.0D, (nz - z) * difference);
            }
        }

        int raw = getLiquidLevel(access, x, y, z);
        if (raw >= 8) {
            boolean falling = false;
            if (isSolid(access, x, y, z - 1) || isSolid(access, x, y, z + 1)
                || isSolid(access, x - 1, y, z)
                || isSolid(access, x + 1, y, z)
                || isSolid(access, x, y + 1, z - 1)
                || isSolid(access, x, y + 1, z + 1)
                || isSolid(access, x - 1, y + 1, z)
                || isSolid(access, x + 1, y + 1, z)) {
                falling = true;
            }
            if (falling) vector = vector.normalize()
                .addVector(0.0D, -6.0D, 0.0D);
        }

        return vector.normalize();
    }

    private static boolean isSolid(IBlockAccess access, int x, int y, int z) {
        Block block = access.getBlock(x, y, z);
        return block.getMaterial() != Material.water && block.getMaterial()
            .isSolid();
    }

    public static double getFlowAngle(IBlockAccess access, int x, int y, int z) {
        Vec3 vector = getFlowVector(access, x, y, z);
        return vector.xCoord == 0.0D && vector.zCoord == 0.0D ? -1000.0D
            : Math.atan2(vector.zCoord, vector.xCoord) - (Math.PI / 2.0D);
    }

    /**
     * Queues a client update received on the network thread. Updates are applied from the client tick.
     */
    public static void queueClientUpdate(int x, int y, int z, int level) {
        CLIENT_UPDATES.add(new ClientUpdate(x, y, z, level));
    }

    /**
     * Drops updates that were queued for the previous client world.
     */
    public static void clearClientUpdates() {
        CLIENT_UPDATES.clear();
    }

    /**
     * Applies queued client updates on the game thread.
     */
    public static void applyClientUpdates(World world) {
        if (world == null || !world.isRemote) return;
        ClientUpdate update;
        while ((update = CLIENT_UPDATES.poll()) != null) {
            setWaterLevel(world, update.x, update.y, update.z, update.level);
        }
    }

    public static void setWaterlogged(World world, int x, int y, int z, boolean waterlogged) {
        setWaterLevel(world, x, y, z, waterlogged ? 0 : -1);
    }

    /**
     * Stores the liquid metadata for a waterloggable block. A negative level removes the water.
     */
    public static void setWaterLevel(World world, int x, int y, int z, int level) {
        if (!enabled()) return;
        if (!world.isRemote && level >= 0 && !isFluidloggable(world.getBlock(x, y, z))) return;
        long key = FluidlogData.key(x, y, z);
        FluidlogData data = getData(world);
        boolean changed = level < 0 ? data.remove(key) : data.setLevel(key, level);
        if (!changed) {
            if (level >= 0) scheduleFluidTick(world, key, 5);
            return;
        }

        if (world.isRemote) {
            // The client changes the water cell without changing the block, so the chunk has to be rebuilt explicitly.
            world.markBlockRangeForRenderUpdate(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1);
            return;
        }

        sendUpdate(world, x, y, z, level);
        world.notifyBlocksOfNeighborChange(x, y, z, Blocks.water);
        scheduleNeighborLiquids(world, x, y, z);
        scheduleAround(world, x, y, z);
        if (level >= 0) scheduleFluidTick(world, key, 5);
    }

    private static void scheduleNeighborLiquids(World world, int x, int y, int z) {
        scheduleLiquid(world, x - 1, y, z);
        scheduleLiquid(world, x + 1, y, z);
        scheduleLiquid(world, x, y - 1, z);
        scheduleLiquid(world, x, y + 1, z);
        scheduleLiquid(world, x, y, z - 1);
        scheduleLiquid(world, x, y, z + 1);
    }

    private static void scheduleLiquid(World world, int x, int y, int z) {
        if (!world.blockExists(x, y, z)) return;
        Block block = world.getBlock(x, y, z);
        if (block == Blocks.flowing_water) world.scheduleBlockUpdate(x, y, z, block, 5);
    }

    /**
     * Called before a liquid block is placed into a waterloggable cell. Returns true when the flow was handled here.
     */
    public static boolean onWaterFlow(World world, int x, int y, int z, int level) {
        if (!enabled()) return false;
        Block block = world.getBlock(x, y, z);
        if (!isFluidloggable(block) || block.getMaterial() == Material.water) return false;
        if (isWaterlogged(world, x, y, z)) {
            // A cell that already contains water is updated by its own tick, exactly like a real liquid block.
            scheduleFluidTick(world, FluidlogData.key(x, y, z), 5);
            return true;
        }
        setWaterLevel(world, x, y, z, level);
        return true;
    }

    public static boolean isFluidloggable(Block block) {
        if (block == null) return false;
        Material material = block.getMaterial();
        if (material == Material.water || material == Material.lava) return false;
        if (block == Blocks.double_stone_slab || block == Blocks.double_wooden_slab) return false;

        // Vanilla blocks that hold water in Java Edition even though they are not a plain cube.
        if (block instanceof BlockSlab || block instanceof BlockStairs
            || block instanceof BlockFence
            || block instanceof BlockFenceGate
            || block instanceof BlockDoor
            || block instanceof BlockTrapDoor
            || block instanceof BlockChest
            || block instanceof BlockEnderChest
            || block instanceof BlockEnchantmentTable
            || block instanceof BlockLadder
            || block instanceof BlockPane
            || block instanceof BlockWall
            || block instanceof BlockSign
            || block instanceof BlockAnvil
            || block instanceof BlockBasePressurePlate) return true;
        if (block == Blocks.iron_bars || block == Blocks.chest
            || block == Blocks.trapped_chest
            || block == Blocks.enchanting_table
            || block == Blocks.end_portal) return true;

        String name = Block.blockRegistry.getNameForObject(block);
        if (name != null) {
            if (name.contains("lectern")) return true;
            parseExtras();
            if (EXTRA_BLOCKS.contains(name)) return true;
        }
        return isCustomShapedWaterloggable(block);
    }

    /**
     * Picks up blocks that use a custom, non-cube model and have a solid body. Fences, walls, slabs and stairs are
     * already matched by their base class; this catches anvils, pressure plates, hoppers and modded equivalents
     * without a per-block list. Decorations that water destroys or ignores in 1.7.10 stay out.
     */
    private static boolean isCustomShapedWaterloggable(Block block) {
        if (!block.getMaterial()
            .isSolid()) return false;
        if (block.renderAsNormalBlock()) return false;
        return !(block instanceof BlockBush || block instanceof BlockCactus
            || block instanceof BlockCake
            || block instanceof BlockCarpet
            || block instanceof BlockCauldron
            || block instanceof BlockDragonEgg
            || block instanceof BlockFarmland
            || block instanceof BlockPortal
            || block instanceof BlockPistonBase
            || block instanceof BlockPistonExtension
            || block instanceof BlockPistonMoving
            || block instanceof BlockTorch
            || block instanceof BlockRedstoneWire
            || block instanceof BlockRailBase
            || block instanceof BlockButton
            || block instanceof BlockLever
            || block instanceof BlockTripWire
            || block instanceof BlockTripWireHook
            || block instanceof BlockFire
            || block instanceof BlockReed
            || block instanceof BlockLilyPad
            || block instanceof BlockSnow
            || block instanceof BlockWeb);
    }

    private static void parseExtras() {
        if (extrasParsed) return;
        extrasParsed = true;
        if (ConfigHandler.fluidlogConfig == null) return;
        for (String name : ConfigHandler.fluidlogConfig.extraBlocks) {
            if (name != null && !name.trim()
                .isEmpty()) EXTRA_BLOCKS.add(name.trim());
        }
    }

    public static Set<Long> getPositions(World world) {
        return getData(world).positions();
    }

    public static boolean isAnyWaterloggedInAABB(World world, AxisAlignedBB box) {
        if (!enabled()) return false;
        int minX = (int) Math.floor(box.minX);
        int maxX = (int) Math.floor(box.maxX);
        int minY = (int) Math.floor(box.minY);
        int maxY = (int) Math.floor(box.maxY);
        int minZ = (int) Math.floor(box.minZ);
        int maxZ = (int) Math.floor(box.maxZ);
        FluidlogData data = getData(world);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (data.contains(FluidlogData.key(x, y, z))) return true;
                }
            }
        }
        return false;
    }

    /**
     * Runs pending water flow ticks for waterlogged blocks. The vanilla liquid block cannot tick them, because the
     * actual block at the position is a fence or a slab, so the manager calls the liquid update directly.
     */
    public static void tickWorld(World world) {
        if (!enabled() || world.isRemote) return;

        if (world.getTotalWorldTime() % 100 == 0) {
            removeStaleEntries(world);
        }

        Map<Long, Long> scheduled = SCHEDULED_TICKS.get(world.provider.dimensionId);
        if (scheduled == null || scheduled.isEmpty()) return;

        long now = world.getTotalWorldTime();
        List<Long> due = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : scheduled.entrySet()) {
            if (entry.getValue() <= now) due.add(entry.getKey());
        }

        for (Long key : due) {
            scheduled.remove(key);
            FluidlogData data = getData(world);
            if (!data.contains(key)) continue;

            int x = FluidlogData.x(key);
            int y = FluidlogData.y(key);
            int z = FluidlogData.z(key);
            if (!world.blockExists(x, y, z)) continue;
            Block block = world.getBlock(x, y, z);
            if (!isFluidloggable(block)) {
                data.remove(key);
                sendUpdate(world, x, y, z, -1);
                continue;
            }

            int level = data.level(key);
            Blocks.flowing_water.updateTick(world, x, y, z, world.rand);

            if (data.contains(key)) {
                int newLevel = data.level(key);
                // Keep ticking while the level is still changing. Stable cells are re-scheduled by a neighbour
                // change, so they do not have to tick every five ticks forever.
                if (newLevel > 0 && newLevel != level) {
                    scheduleFluidTick(world, key, 5);
                } else if (newLevel == 0 && level != 0) {
                    scheduleAround(world, x, y, z);
                }
            }
        }
    }

    public static void validateWorld(World world) {
        if (!enabled() || world.isRemote) return;
        removeStaleEntries(world);
    }

    private static void removeStaleEntries(World world) {
        FluidlogData data = getData(world);
        List<Long> remove = new ArrayList<>();
        for (Long key : data.positions()) {
            int x = FluidlogData.x(key);
            int y = FluidlogData.y(key);
            int z = FluidlogData.z(key);
            if (!world.blockExists(x, y, z)) continue;
            Block block = world.getBlock(x, y, z);
            if (!isFluidloggable(block)) remove.add(key);
        }
        for (Long key : remove) {
            data.remove(key);
            sendUpdate(world, FluidlogData.x(key), FluidlogData.y(key), FluidlogData.z(key), -1);
        }
    }

    public static void scheduleAround(World world, int x, int y, int z) {
        if (world.isRemote) return;
        scheduleIfWaterlogged(world, x, y, z);
        scheduleIfWaterlogged(world, x - 1, y, z);
        scheduleIfWaterlogged(world, x + 1, y, z);
        scheduleIfWaterlogged(world, x, y - 1, z);
        scheduleIfWaterlogged(world, x, y + 1, z);
        scheduleIfWaterlogged(world, x, y, z - 1);
        scheduleIfWaterlogged(world, x, y, z + 1);
    }

    private static void scheduleIfWaterlogged(World world, int x, int y, int z) {
        long key = FluidlogData.key(x, y, z);
        if (getData(world).contains(key)) scheduleFluidTick(world, key, 5);
    }

    public static void scheduleFluidTick(World world, long key, int delay) {
        if (world.isRemote) return;
        Map<Long, Long> scheduled = SCHEDULED_TICKS
            .computeIfAbsent(world.provider.dimensionId, id -> new ConcurrentHashMap<>());
        long due = world.getTotalWorldTime() + delay;
        scheduled.compute(key, (ignored, previous) -> previous == null ? due : Math.min(previous, due));
    }

    public static void syncTo(EntityPlayerMP player) {
        if (!enabled() || NetworkHandler.INSTANCE == null) return;
        World world = player.worldObj;
        FluidlogData data = getData(world);
        for (Long key : data.positions()) {
            int x = FluidlogData.x(key);
            int z = FluidlogData.z(key);
            if (player.getDistanceSq(x + 0.5D, player.posY, z + 0.5D) > 256.0D * 256.0D) continue;
            send(player, x, FluidlogData.y(key), z, data.level(key));
        }
    }

    private static void sendUpdate(World world, int x, int y, int z, int level) {
        if (NetworkHandler.INSTANCE == null) return;
        for (Object object : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) object;
            if (player.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) > 128.0D * 128.0D) continue;
            if (player instanceof EntityPlayerMP) send((EntityPlayerMP) player, x, y, z, level);
        }
    }

    private static void send(EntityPlayerMP player, int x, int y, int z, int level) {
        NetworkHandler.INSTANCE.sendTo(new PacketFluidlog(x, y, z, level), player);
    }

    private static final class ClientUpdate {

        private final int x;
        private final int y;
        private final int z;
        private final int level;

        private ClientUpdate(int x, int y, int z, int level) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.level = level;
        }
    }
}
