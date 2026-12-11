package com.marrybye.aquaacrobatics.common.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.util.WaterHelper;
import com.marrybye.aquaacrobatics.config.ConfigHandler;
import com.marrybye.aquaacrobatics.entity.IBubbleColumnInteractable;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Technical block for a bubble column. Metadata 0 rises, metadata 1 drags down.
 */
public class BlockBubbleColumn extends Block implements IWaterCellBlock {

    public static final int UP = 0;
    public static final int DOWN = 1;

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockBubbleColumn() {
        super(Material.water);
        setHardness(0.0F);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        setLightOpacity(0);
        setTickRandomly(true);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return AquaRenderTypes.bubbleColumn;
    }

    @Override
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        world.scheduleBlockUpdate(x, y, z, this, 5);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (ConfigHandler.miscellaneousConfig == null || !ConfigHandler.miscellaneousConfig.bubbleColumns) {
            world.setBlock(x, y, z, Blocks.water);
            return;
        }
        int meta = world.getBlockMetadata(x, y, z);
        Block below = world.getBlock(x, y - 1, z);
        boolean supported = below == this || (meta == UP ? below == ModBlocks.magmaBlock : below == Blocks.soul_sand);
        if (!supported) {
            world.setBlock(x, y, z, Blocks.water);
            return;
        }
        if (world.getBlock(x, y + 1, z)
            .getMaterial() == Material.water) {
            world.setBlock(x, y + 1, z, this, meta, 2);
        }
        world.scheduleBlockUpdate(x, y, z, this, 10);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (ConfigHandler.miscellaneousConfig == null || !ConfigHandler.miscellaneousConfig.bubbleColumns) return;
        if (!(entity instanceof IBubbleColumnInteractable)) return;
        boolean down = world.getBlockMetadata(x, y, z) == DOWN;
        boolean waterAbove = WaterHelper.isWater(world, x, y + 1, z);
        if (waterAbove) ((IBubbleColumnInteractable) entity).onEnterBubbleColumn(down);
        else((IBubbleColumnInteractable) entity).onEnterBubbleColumnWithAirAbove(down);
    }

    @Override
    public int getLightOpacity(IBlockAccess world, int x, int y, int z) {
        return 1;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("minecraft:water_still");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (ConfigHandler.miscellaneousConfig == null || !ConfigHandler.miscellaneousConfig.bubbleColumns) return;
        // The client samples this method from random positions around the player, so a single column needs a high
        // chance per call to be visible.
        if (random.nextInt(2) != 0) return;
        int meta = world.getBlockMetadata(x, y, z);
        com.marrybye.aquaacrobatics.client.particle.BubbleColumnParticles.spawn(world, x, y, z, meta == UP, random);
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        Block block = world.getBlock(x, y, z);
        return block != this && super.shouldSideBeRendered(world, x, y, z, side);
    }
}
