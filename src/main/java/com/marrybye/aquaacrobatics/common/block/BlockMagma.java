package com.marrybye.aquaacrobatics.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.config.ConfigHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockMagma extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockMagma() {
        super(Material.rock);
        setHardness(0.5F);
        setResistance(0.5F);
        setStepSound(soundTypeStone);
        setLightLevel(0.3F);
        setTickRandomly(true);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, java.util.Random random) {
        if (ConfigHandler.miscellaneousConfig == null || !ConfigHandler.miscellaneousConfig.bubbleColumns) return;
        if (world.getBlock(x, y + 1, z)
            .getMaterial() == Material.water) {
            world.setBlock(x, y + 1, z, ModBlocks.bubbleColumn, BlockBubbleColumn.UP, 2);
        }
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        world.scheduleBlockUpdate(x, y, z, this, 20);
    }

    @Override
    public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityLivingBase) {
            entity.attackEntityFrom(DamageSource.onFire, 1.0F);
        }
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityLivingBase && entity.onGround) {
            entity.attackEntityFrom(DamageSource.onFire, 1.0F);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("aquaacrobatics:magma");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }
}
