package com.marrybye.aquaacrobatics.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.config.ConfigHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Simplified conduit. A prismarine frame of at least sixteen blocks within a three block radius activates it.
 */
public class BlockConduit extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockConduit() {
        super(Material.rock);
        setHardness(3.0F);
        setResistance(6.0F);
        setStepSound(soundTypeStone);
        setLightLevel(1.0F);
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
        return AquaRenderTypes.conduit;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityConduit();
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        world.scheduleBlockUpdate(x, y, z, this, 40);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, java.util.Random random) {
        if (world.isRemote || ConfigHandler.oceanConfig == null || !ConfigHandler.oceanConfig.enableConduit) return;
        if (!isFrameComplete(world, x, y, z)) {
            world.scheduleBlockUpdate(x, y, z, this, 40);
            return;
        }
        @SuppressWarnings("unchecked")
        List<EntityPlayer> players = world.getEntitiesWithinAABB(
            EntityPlayer.class,
            net.minecraft.util.AxisAlignedBB.getBoundingBox(x - 32, y - 32, z - 32, x + 33, y + 33, z + 33));
        for (EntityPlayer player : players) {
            player.addPotionEffect(new PotionEffect(Potion.waterBreathing.id, 220, 0, true));
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 220, 0, true));
            player.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 220, 0, true));
        }
        world.scheduleBlockUpdate(x, y, z, this, 40);
    }

    public static boolean isFrameComplete(World world, int x, int y, int z) {
        int count = 0;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    Block block = world.getBlock(x + dx, y + dy, z + dz);
                    if (block == ModBlocks.prismarine) count++;
                }
            }
        }
        return count >= 16;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("aquaacrobatics:conduit");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }
}
