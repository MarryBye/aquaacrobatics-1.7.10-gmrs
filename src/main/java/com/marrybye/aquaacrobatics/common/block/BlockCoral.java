package com.marrybye.aquaacrobatics.common.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.util.WaterHelper;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A coral block. Metadata 0-4 are the five living colours, 5-9 the dead variants.
 */
public class BlockCoral extends Block {

    public static final int COLOURS = 5;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockCoral() {
        super(Material.rock);
        setHardness(1.5F);
        setResistance(6.0F);
        setStepSound(soundTypeStone);

    }

    @Override
    public int damageDropped(int meta) {
        return meta >= COLOURS ? meta - COLOURS : meta;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) >= COLOURS ? world.getBlockMetadata(x, y, z) - COLOURS
            : world.getBlockMetadata(x, y, z);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta < COLOURS && !WaterHelper.isTouchingWater(world, x, y, z)) {
            world.setBlockMetadataWithNotify(x, y, z, meta + COLOURS, 2);
        }
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        // The random tick is enough to turn coral dead when the water is removed. Scheduling a block update for
        // every coral block of a generated reef caused a large update queue and generation stutter.
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour) {
        if (!world.isRemote && world.getBlockMetadata(x, y, z) < COLOURS
            && !WaterHelper.isTouchingWater(world, x, y, z)) {
            world.scheduleBlockUpdate(x, y, z, this, 40 + world.rand.nextInt(40));
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int meta = 0; meta < COLOURS; meta++) {
            list.add(new ItemStack(item, 1, meta));
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        String[] names = { "tube", "brain", "bubble", "fire", "horn" };
        icons = new IIcon[COLOURS * 2];
        for (int i = 0; i < COLOURS; i++) {
            icons[i] = register.registerIcon("aquaacrobatics:" + names[i] + "_coral_block");
            icons[i + COLOURS] = register.registerIcon("aquaacrobatics:dead_" + names[i] + "_coral_block");
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        int safe = meta & 15;
        if (safe >= icons.length) safe = 0;
        return icons[safe];
    }
}
