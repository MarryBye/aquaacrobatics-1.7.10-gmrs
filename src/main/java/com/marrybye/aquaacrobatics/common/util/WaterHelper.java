package com.marrybye.aquaacrobatics.common.util;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;

/**
 * Small helpers shared by the ocean content and the fluid logging system.
 */
public final class WaterHelper {

    private WaterHelper() {}

    public static boolean isWater(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block.getMaterial() == Material.water) return true;
        return world instanceof World && FluidlogManager.isWaterlogged((World) world, x, y, z);
    }

    public static boolean isWaterOrBubble(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block.getMaterial() == Material.water) return true;
        return world instanceof World && FluidlogManager.isWaterlogged((World) world, x, y, z);
    }

    public static boolean isTouchingWater(World world, int x, int y, int z) {
        for (int side = 0; side < 6; side++) {
            int nx = x + (side == 0 ? -1 : side == 1 ? 1 : 0);
            int ny = y + (side == 2 ? -1 : side == 3 ? 1 : 0);
            int nz = z + (side == 4 ? -1 : side == 5 ? 1 : 0);
            if (isWater(world, nx, ny, nz)) return true;
        }
        return false;
    }

    public static boolean isUnderwater(World world, int x, int y, int z) {
        return isWater(world, x, y + 1, z);
    }
}
