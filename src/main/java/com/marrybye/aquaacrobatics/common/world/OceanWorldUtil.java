package com.marrybye.aquaacrobatics.common.world;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public final class OceanWorldUtil {

    private OceanWorldUtil() {}

    /** Returns the y coordinate of the first non-water block below the ocean surface. */
    public static int findFloor(World world, int x, int z) {
        for (int y = 62; y > 2; y--) {
            Block block = world.getBlock(x, y, z);
            if (block.getMaterial() == Material.water || block == Blocks.ice || block.getMaterial() == Material.air)
                continue;
            return y;
        }
        return 30;
    }

    public static boolean isWaterAbove(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial() == Material.water;
    }

    public static boolean isSeaFloor(Block block) {
        return block == Blocks.sand || block == Blocks.dirt
            || block == Blocks.gravel
            || block == Blocks.clay
            || block == Blocks.sandstone;
    }
}
