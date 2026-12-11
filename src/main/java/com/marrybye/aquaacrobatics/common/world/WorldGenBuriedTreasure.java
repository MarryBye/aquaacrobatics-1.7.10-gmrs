package com.marrybye.aquaacrobatics.common.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;

public final class WorldGenBuriedTreasure {

    private WorldGenBuriedTreasure() {}

    public static void tryGenerate(World world, Random random, int chunkX, int chunkZ) {
        if (random.nextInt(180) != 0) return;
        int x = chunkX * 16 + 4 + random.nextInt(8);
        int z = chunkZ * 16 + 4 + random.nextInt(8);
        int floor = OceanWorldUtil.findFloor(world, x, z);
        if (floor < 20 || floor > 60) return;
        int y = floor - 3;
        while (y > 4 && (world.getBlock(x, y, z)
            .getMaterial() == net.minecraft.block.material.Material.water
            || world.getBlock(x, y, z)
                .getMaterial() == net.minecraft.block.material.Material.air)) {
            y--;
        }
        if (y <= 4) return;
        world.setBlock(x, y, z, Blocks.chest, 2, 2);
        if (world.getBlock(x, y + 1, z)
            .getMaterial() == net.minecraft.block.material.Material.water) {
            com.marrybye.aquaacrobatics.common.fluid.FluidlogManager.setWaterlogged(world, x, y, z, true);
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityChest) {
            OceanLoot.fillBuriedTreasure((TileEntityChest) tile, random);
        }
    }
}
