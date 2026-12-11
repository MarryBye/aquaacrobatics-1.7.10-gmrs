package com.marrybye.aquaacrobatics.common.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.block.ModBlocks;

public final class WorldGenCoral {

    private WorldGenCoral() {}

    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        // A warm ocean chunk carries several reef patches. Each patch is a small plateau with plants, fans and
        // pickles on top, which produces the dense 1.13 reef look instead of isolated coral dots.
        int clusters = 1 + random.nextInt(2);
        for (int cluster = 0; cluster < clusters; cluster++) {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);
            int floor = OceanWorldUtil.findFloor(world, x, z);
            if (floor < 14 || floor > 58 || !OceanWorldUtil.isWaterAbove(world, x, floor + 1, z)) continue;
            Block ground = world.getBlock(x, floor, z);
            if (!OceanWorldUtil.isSeaFloor(ground)) continue;

            int colour = random.nextInt(5);
            int radius = 2 + random.nextInt(2);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radius * radius + radius) continue;
                    if (random.nextFloat() < 0.22F) continue;
                    int bx = x + dx;
                    int bz = z + dz;
                    int by = floor;
                    // The old code re-ran the full 60-block floor scan for every reef cell. The reef sits on a
                    // near-flat shelf, so a three-block local check is enough and removes most of the generation
                    // cost.
                    if (!OceanWorldUtil.isSeaFloor(world.getBlock(bx, by, bz))) {
                        if (OceanWorldUtil.isSeaFloor(world.getBlock(bx, by - 1, bz))) by--;
                        else if (OceanWorldUtil.isSeaFloor(world.getBlock(bx, by + 1, bz))) by++;
                        else continue;
                    }
                    if (Math.abs(by - floor) > 2) continue;
                    world.setBlock(bx, by, bz, ModBlocks.coralBlock, colour, 2);
                    if (!OceanWorldUtil.isWaterAbove(world, bx, by + 1, bz)) continue;
                    float roll = random.nextFloat();
                    if (roll < 0.28F) {
                        world.setBlock(bx, by + 1, bz, ModBlocks.coralPlant, colour, 2);
                    } else if (roll < 0.40F) {
                        world.setBlock(bx, by + 1, bz, ModBlocks.coralFan, colour, 2);
                    } else if (roll < 0.44F) {
                        world.setBlock(bx, by + 1, bz, ModBlocks.seaPickle, random.nextInt(4), 2);
                    }
                }
            }
            // Tall coral pillars, like the columns in modern reefs.
            int pillars = 1 + random.nextInt(3);
            for (int pillar = 0; pillar < pillars; pillar++) {
                int px = x + random.nextInt(radius * 2 + 1) - radius;
                int pz = z + random.nextInt(radius * 2 + 1) - radius;
                int py = OceanWorldUtil.findFloor(world, px, pz);
                if (Math.abs(py - floor) > 2 || !OceanWorldUtil.isSeaFloor(world.getBlock(px, py, pz))) continue;
                int height = 2 + random.nextInt(4);
                for (int dy = 1; dy <= height; dy++) {
                    if (!OceanWorldUtil.isWaterAbove(world, px, py + dy, pz)) break;
                    world.setBlock(px, py + dy, pz, ModBlocks.coralBlock, colour, 2);
                }
            }
        }
    }
}
