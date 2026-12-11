package com.marrybye.aquaacrobatics.common.world;

import java.util.Random;

import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.block.ModBlocks;

public final class WorldGenSeagrass {

    private WorldGenSeagrass() {}

    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        int patches = 1 + random.nextInt(3);
        for (int patch = 0; patch < patches; patch++) {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);
            int floor = OceanWorldUtil.findFloor(world, x, z);
            if (floor < 20 || floor > 58 || !OceanWorldUtil.isWaterAbove(world, x, floor + 1, z)) continue;
            if (!OceanWorldUtil.isSeaFloor(world.getBlock(x, floor, z))) continue;
            if (random.nextBoolean() && OceanWorldUtil.isWaterAbove(world, x, floor + 2, z)) {
                world.setBlock(x, floor + 1, z, ModBlocks.seagrass, 1, 2);
                world.setBlock(x, floor + 2, z, ModBlocks.seagrass, 2, 2);
            } else {
                world.setBlock(x, floor + 1, z, ModBlocks.seagrass, 0, 2);
            }
            if (random.nextInt(12) == 0 && OceanWorldUtil.isWaterAbove(world, x, floor + 1, z)) {
                world.setBlock(x, floor + 1, z, ModBlocks.seaPickle, random.nextInt(4), 2);
            }
        }
    }
}
