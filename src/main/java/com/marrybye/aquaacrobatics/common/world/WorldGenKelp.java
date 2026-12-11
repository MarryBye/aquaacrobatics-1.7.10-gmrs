package com.marrybye.aquaacrobatics.common.world;

import java.util.Random;

import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.block.ModBlocks;

public final class WorldGenKelp {

    private WorldGenKelp() {}

    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        int columns = 1 + random.nextInt(2);
        for (int i = 0; i < columns; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);
            int floor = OceanWorldUtil.findFloor(world, x, z);
            if (floor < 20 || floor > 56 || !OceanWorldUtil.isWaterAbove(world, x, floor + 1, z)) continue;
            int height = 3 + random.nextInt(8);
            for (int dy = 1; dy <= height; dy++) {
                if (!OceanWorldUtil.isWaterAbove(world, x, floor + dy, z)) break;
                world.setBlock(x, floor + dy, z, ModBlocks.kelp, Math.min(16, dy), 2);
            }
        }
    }
}
