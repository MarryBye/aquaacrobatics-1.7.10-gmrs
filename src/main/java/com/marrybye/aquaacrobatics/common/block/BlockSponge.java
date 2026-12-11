package com.marrybye.aquaacrobatics.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Sponge with a wet and a dry state. The dry state absorbs nearby water and turns wet.
 */
public class BlockSponge extends Block {

    public static final int DRY = 0;
    public static final int WET = 1;

    @SideOnly(Side.CLIENT)
    private IIcon dryIcon;
    @SideOnly(Side.CLIENT)
    private IIcon wetIcon;

    public BlockSponge() {
        super(Material.sponge);
        setHardness(0.6F);
        setStepSound(soundTypeGrass);
        setTickRandomly(true);
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!world.isRemote && world.getBlockMetadata(x, y, z) == DRY) absorb(world, x, y, z);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, java.util.Random random) {
        if (!world.isRemote && world.getBlockMetadata(x, y, z) == DRY) absorb(world, x, y, z);
    }

    private void absorb(World world, int x, int y, int z) {
        int radius = 5;
        int absorbed = 0;
        for (int dx = -radius; dx <= radius && absorbed < 64; dx++) {
            for (int dy = -radius; dy <= radius && absorbed < 64; dy++) {
                for (int dz = -radius; dz <= radius && absorbed < 64; dz++) {
                    int bx = x + dx, by = y + dy, bz = z + dz;
                    if (world.getBlock(bx, by, bz)
                        .getMaterial() == Material.water && world.getBlockMetadata(bx, by, bz) == 0) {
                        world.setBlockToAir(bx, by, bz);
                        absorbed++;
                    } else
                        if (com.marrybye.aquaacrobatics.common.fluid.FluidlogManager.isWaterlogged(world, bx, by, bz)) {
                            com.marrybye.aquaacrobatics.common.fluid.FluidlogManager
                                .setWaterlogged(world, bx, by, bz, false);
                            absorbed++;
                        }
                }
            }
        }
        if (absorbed > 0) world.setBlockMetadataWithNotify(x, y, z, WET, 2);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, DRY));
        list.add(new ItemStack(item, 1, WET));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        dryIcon = register.registerIcon("aquaacrobatics:sponge");
        wetIcon = register.registerIcon("aquaacrobatics:wet_sponge");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return meta == WET ? wetIcon : dryIcon;
    }
}
