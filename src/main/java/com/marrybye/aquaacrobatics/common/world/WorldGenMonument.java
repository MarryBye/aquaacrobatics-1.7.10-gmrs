package com.marrybye.aquaacrobatics.common.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.block.BlockSponge;
import com.marrybye.aquaacrobatics.common.block.ModBlocks;
import com.marrybye.aquaacrobatics.common.entity.EntityGuardian;

public final class WorldGenMonument {

    private static final int REGION_CHUNKS = 24;
    private static final int RADIUS = 14;

    private WorldGenMonument() {}

    public static void tryGenerate(World world, Random random, int chunkX, int chunkZ) {
        int regionX = Math.floorDiv(chunkX, REGION_CHUNKS);
        int regionZ = Math.floorDiv(chunkZ, REGION_CHUNKS);
        for (int rx = regionX - 1; rx <= regionX + 1; rx++) {
            for (int rz = regionZ - 1; rz <= regionZ + 1; rz++) {
                long hash = rx * 341873128712L ^ rz * 132897987541L ^ 0x5DEECE66DL;
                int offsetX = (int) Math.floorMod(hash, 16L);
                int offsetZ = (int) Math.floorMod(hash >>> 8, 16L);
                int originChunkX = rx * REGION_CHUNKS + 4 + offsetX;
                int originChunkZ = rz * REGION_CHUNKS + 4 + offsetZ;
                // The monument is 29 blocks wide. Every chunk touched by that footprint must build its own slice,
                // otherwise only the origin chunk gets a roof and the rest of the temple is missing.
                if (Math.abs(chunkX - originChunkX) > 2 || Math.abs(chunkZ - originChunkZ) > 2) continue;
                int originX = originChunkX * 16 + 8;
                int originZ = originChunkZ * 16 + 8;
                if (!AquaBiomes.isDeep(world.getBiomeGenForCoords(originX, originZ))) continue;
                // A fixed base keeps every chunk of the monument aligned. Deep-ocean floors sit around this
                // height; sampling each chunk separately made the temple steps uneven at chunk borders.
                int baseY = 32;
                build(world, chunkX, chunkZ, originX, baseY, originZ);
                if (chunkX == originChunkX && chunkZ == originChunkZ) {
                    spawnGuardians(world, originX, baseY + 2, originZ);
                }
                return;
            }
        }
    }

    private static void build(World world, int chunkX, int chunkZ, int originX, int originY, int originZ) {
        int minX = chunkX * 16;
        int minZ = chunkZ * 16;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                int dx = x - originX;
                int dz = z - originZ;
                int adx = Math.abs(dx);
                int adz = Math.abs(dz);
                if (adx > RADIUS || adz > RADIUS) continue;

                // Base and roof.
                place(world, x, originY, z, ModBlocks.prismarine, 1);
                place(world, x, originY + 6, z, ModBlocks.prismarine, 1);

                // Outer walls.
                if (adx == RADIUS || adz == RADIUS) {
                    for (int y = 1; y <= 5; y++) place(world, x, originY + y, z, ModBlocks.prismarine, 0);
                }

                // Four corner towers, with a lantern on each roof.
                if (adx >= 9 && adx <= 11 && adz >= 9 && adz <= 11) {
                    for (int y = 1; y <= 9; y++) place(world, x, originY + y, z, ModBlocks.prismarine, 0);
                    if (adx == 10 && adz == 10) place(world, x, originY + 10, z, ModBlocks.seaLantern, 0);
                }

                // Central spire.
                if (adx <= 2 && adz <= 2) {
                    for (int y = 1; y <= 8; y++) place(world, x, originY + y, z, ModBlocks.prismarine, 2);
                    if (adx == 0 && adz == 0) place(world, x, originY + 9, z, ModBlocks.seaLantern, 0);
                }

                // Central treasure room.
                if (adx <= 4 && adz <= 4) {
                    place(world, x, originY, z, ModBlocks.prismarine, 2);
                    if (adx <= 2 && adz <= 2) place(world, x, originY + 1, z, Blocks.gold_block, 0);
                }

                // Sponge room in one corner.
                if (dx >= 5 && dx <= 8 && dz >= 5 && dz <= 8) {
                    place(world, x, originY + 1, z, ModBlocks.sponge, BlockSponge.WET);
                    place(world, x, originY + 2, z, ModBlocks.sponge, BlockSponge.WET);
                }

                // Sea lantern band around the roof.
                if ((adx == 12 || adz == 12) && (adx + adz) % 4 == 0) {
                    place(world, x, originY + 5, z, ModBlocks.seaLantern, 0);
                }
            }
        }
    }

    private static void place(World world, int x, int y, int z, Block block, int meta) {
        if (y <= 0 || y >= 255) return;
        world.setBlock(x, y, z, block, meta, 2);
    }

    private static void spawnGuardians(World world, int x, int y, int z) {
        if (world.isRemote) return;
        int count = 1 + world.rand.nextInt(3);
        for (int i = 0; i < count; i++) {
            EntityGuardian guardian = new EntityGuardian(world);
            guardian.setPosition(
                x + world.rand.nextDouble() * 8.0D - 4.0D,
                y + world.rand.nextDouble() * 3.0D,
                z + world.rand.nextDouble() * 8.0D - 4.0D);
            world.spawnEntityInWorld(guardian);
        }
        EntityGuardian elder = new EntityGuardian(world);
        elder.setElder(true);
        elder.setPosition(x + 0.5D, y + 1.0D, z + 0.5D);
        world.spawnEntityInWorld(elder);
    }
}
