package com.marrybye.aquaacrobatics.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockDriedKelp extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon top;
    @SideOnly(Side.CLIENT)
    private IIcon side;
    @SideOnly(Side.CLIENT)
    private IIcon bottom;

    public BlockDriedKelp() {
        super(Material.plants);
        setHardness(0.5F);
        setStepSound(soundTypeGrass);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        top = register.registerIcon("aquaacrobatics:dried_kelp_top");
        side = register.registerIcon("aquaacrobatics:dried_kelp_side");
        bottom = register.registerIcon("aquaacrobatics:dried_kelp_bottom");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return side == 1 ? top : side == 0 ? bottom : this.side;
    }
}
