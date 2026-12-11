package com.marrybye.aquaacrobatics.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockSeaLantern extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockSeaLantern() {
        super(Material.glass);
        setHardness(0.3F);
        setResistance(1.5F);
        setStepSound(soundTypeGlass);
        setLightLevel(1.0F);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("aquaacrobatics:sea_lantern");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }
}
