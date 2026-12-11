package com.marrybye.aquaacrobatics.common.item;

import net.minecraft.item.Item;

import com.marrybye.aquaacrobatics.common.AquaCreativeTab;

public class ItemAqua extends Item {

    public ItemAqua(String name) {
        setTextureName("aquaacrobatics:" + name);
        setUnlocalizedName("aquaacrobatics." + name);
        setCreativeTab(AquaCreativeTab.INSTANCE);
    }
}
