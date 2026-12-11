package com.marrybye.aquaacrobatics.common;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.marrybye.aquaacrobatics.common.item.ModItems;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class AquaCreativeTab extends CreativeTabs {

    public static final AquaCreativeTab INSTANCE = new AquaCreativeTab();

    public AquaCreativeTab() {
        super("aquaacrobatics");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getTabIconItem() {
        return ModItems.nautilusShell;
    }
}
