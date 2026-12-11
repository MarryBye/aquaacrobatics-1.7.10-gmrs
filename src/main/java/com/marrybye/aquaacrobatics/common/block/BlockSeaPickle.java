package com.marrybye.aquaacrobatics.common.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.item.ModItems;
import com.marrybye.aquaacrobatics.common.util.WaterHelper;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockSeaPickle extends Block implements IWaterCellBlock {

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockSeaPickle() {
        super(Material.water);
        setHardness(0.0F);
        setStepSound(soundTypeGrass);
        setTickRandomly(true);
    }

    public static int count(int meta) {
        return (meta & 3) + 1;
    }

    public static boolean dead(int meta) {
        return (meta & 4) != 0;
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
        return AquaRenderTypes.seaPickle;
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
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
        int count = count(world.getBlockMetadata(x, y, z));
        float width = 0.15F + count * 0.06F;
        return AxisAlignedBB.getBoundingBox(
            x + 0.5F - width,
            y,
            z + 0.5F - width,
            x + 0.5F + width,
            y + 0.15F + count * 0.05F,
            z + 0.5F + width);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return world.getBlock(x, y - 1, z)
            .isSideSolid(world, x, y - 1, z, net.minecraftforge.common.util.ForgeDirection.UP)
            && WaterHelper.isTouchingWater(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour) {
        if (!canBlockStay(world, x, y, z)) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        if (!WaterHelper.isTouchingWater(world, x, y, z) && !dead(meta)) {
            world.setBlockMetadataWithNotify(x, y, z, meta | 4, 2);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        int meta = world.getBlockMetadata(x, y, z);
        if (held == null || held.getItem() != Item.getItemFromBlock(this) || count(meta) >= 4) return false;
        if (!world.isRemote) {
            world.setBlockMetadataWithNotify(x, y, z, (meta & 4) | (count(meta)), 2);
            if (!player.capabilities.isCreativeMode) {
                held.stackSize--;
                if (held.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
            }
        }
        return true;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return dead(world.getBlockMetadata(x, y, z)) ? 0 : 6;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        return count(meta);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return ModItems.seaPickle;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < 4; i++) list.add(new ItemStack(item, 1, i));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("aquaacrobatics:sea_pickle");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public int getLightOpacity(IBlockAccess world, int x, int y, int z) {
        return 1;
    }
}
