package com.marrybye.aquaacrobatics.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockPrismarine extends Block {

    public static final int NORMAL = 0;
    public static final int BRICKS = 1;
    public static final int DARK = 2;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockPrismarine() {
        super(Material.rock);
        setHardness(1.5F);
        setResistance(10.0F);
        setStepSound(soundTypeStone);
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int meta = 0; meta < 3; meta++) list.add(new ItemStack(item, 1, meta));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        icons = new IIcon[] { register.registerIcon("aquaacrobatics:prismarine"),
            register.registerIcon("aquaacrobatics:prismarine_bricks"),
            register.registerIcon("aquaacrobatics:dark_prismarine") };
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icons[Math.max(0, Math.min(2, meta))];
    }
}
