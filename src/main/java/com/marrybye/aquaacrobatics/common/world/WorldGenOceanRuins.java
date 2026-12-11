package com.marrybye.aquaacrobatics.common.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.block.ModBlocks;

public final class WorldGenOceanRuins {

    private WorldGenOceanRuins() {}

    public static void tryGenerate(World world, Random random, int chunkX, int chunkZ) {
        if (random.nextInt(90) != 0) return;
        int x = chunkX * 16 + 3 + random.nextInt(10);
        int z = chunkZ * 16 + 3 + random.nextInt(10);
        int floor = OceanWorldUtil.findFloor(world, x, z);
        if (floor < 20 || floor > 56 || !OceanWorldUtil.isWaterAbove(world, x, floor + 1, z)) return;

        int size = 2 + random.nextInt(3);
        for (int dx = -size; dx <= size; dx++) {
            for (int dz = -size; dz <= size; dz++) {
                if (random.nextFloat() < 0.25F) continue;
                int bx = x + dx;
                int bz = z + dz;
                int by = OceanWorldUtil.findFloor(world, bx, bz);
                if (Math.abs(by - floor) > 1) continue;
                if (random.nextBoolean()) world.setBlock(bx, by, bz, ModBlocks.prismarine, 1, 2);
                else world.setBlock(bx, by, bz, Blocks.gravel, 0, 2);
                if (random.nextInt(5) == 0) {
                    world.setBlock(bx, by + 1, bz, ModBlocks.prismarine, 0, 2);
                }
            }
        }
        int chestY = floor + 1;
        world.setBlock(x, chestY, z, Blocks.chest, 2, 2);
        com.marrybye.aquaacrobatics.common.fluid.FluidlogManager.setWaterlogged(world, x, chestY, z, true);
        TileEntity tile = world.getTileEntity(x, chestY, z);
        if (tile instanceof TileEntityChest) OceanLoot.fillRuinChest((TileEntityChest) tile, random);
    }
}
