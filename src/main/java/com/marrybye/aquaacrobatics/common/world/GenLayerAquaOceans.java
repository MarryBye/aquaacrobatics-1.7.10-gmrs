package com.marrybye.aquaacrobatics.common.world;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

/**
 * Final biome layer that replaces vanilla oceans with the modern temperature variants.
 *
 * <p>
 * The temperature is a low frequency field, not a per-cell roll: neighbouring cells share the same climate, so a
 * warm ocean is a real region instead of scattered single-cell speckles. The 1:4 layer is later expanded by the
 * voronoi zoom, which keeps the coastlines smooth.
 * </p>
 */
public class GenLayerAquaOceans extends GenLayer {

    private final long seed;

    public GenLayerAquaOceans(long seed, GenLayer parent) {
        super(seed);
        this.seed = seed;
        this.parent = parent;
    }

    @Override
    public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
        int[] input = parent.getInts(areaX, areaY, areaWidth, areaHeight);
        int[] output = IntCache.getIntCache(areaWidth * areaHeight);
        for (int z = 0; z < areaHeight; z++) {
            for (int x = 0; x < areaWidth; x++) {
                int biome = input[x + z * areaWidth];
                int worldX = areaX + x;
                int worldZ = areaY + z;
                output[x + z * areaWidth] = map(biome, worldX, worldZ);
            }
        }
        return output;
    }

    private int map(int biome, int x, int z) {
        if (biome == BiomeGenBase.ocean.biomeID) return ocean(false, x, z);
        if (biome == BiomeGenBase.deepOcean.biomeID) return ocean(true, x, z);
        if (biome == BiomeGenBase.frozenOcean.biomeID) {
            return climate(x, z) > 0.52D ? AquaBiomes.coldOcean.biomeID : AquaBiomes.frozenOcean.biomeID;
        }
        return biome;
    }

    private int ocean(boolean deep, int x, int z) {
        double temperature = climate(x, z);
        if (temperature > 0.30D) {
            return deep ? AquaBiomes.deepWarmOcean.biomeID : AquaBiomes.warmOcean.biomeID;
        }
        if (temperature > 0.02D) {
            return deep ? AquaBiomes.deepLukewarmOcean.biomeID : AquaBiomes.lukewarmOcean.biomeID;
        }
        if (temperature > -0.30D) {
            return deep ? AquaBiomes.deepColdOcean.biomeID : AquaBiomes.coldOcean.biomeID;
        }
        return deep ? AquaBiomes.deepFrozenOcean.biomeID : AquaBiomes.frozenOcean.biomeID;
    }

    /**
     * Coherent climate in the range roughly [-0.75, 0.75]. The first octaves make broad belts, the sine terms keep
     * the belts oriented instead of forming round blobs.
     */
    private double climate(int x, int z) {
        double noise = 0.70D * valueNoise(x * 0.004D, z * 0.004D, 0L) + 0.30D * valueNoise(x * 0.011D, z * 0.011D, 1L);
        double belt = Math.sin((z + (seed & 4095L)) * 0.0008D) * 0.25D
            + Math.cos((x - (seed >> 8 & 4095L)) * 0.0006D) * 0.10D;
        return noise + belt;
    }

    private static double valueNoise(double x, double z, long salt) {
        int x0 = floor(x);
        int z0 = floor(z);
        double fx = x - x0;
        double fz = z - z0;
        double sx = fx * fx * (3.0D - 2.0D * fx);
        double sz = fz * fz * (3.0D - 2.0D * fz);
        double v00 = hash(x0, z0, salt);
        double v10 = hash(x0 + 1, z0, salt);
        double v01 = hash(x0, z0 + 1, salt);
        double v11 = hash(x0 + 1, z0 + 1, salt);
        double top = v00 + (v10 - v00) * sx;
        double bottom = v01 + (v11 - v01) * sx;
        return top + (bottom - top) * sz;
    }

    private static double hash(int x, int z, long salt) {
        long h = x * 341873128712L ^ z * 132897987541L ^ salt * 0x9E3779B97F4A7C15L;
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= h >>> 33;
        return ((h & 0xFFFFFFL) / (double) 0xFFFFFFL) * 2.0D - 1.0D;
    }

    private static int floor(double value) {
        int i = (int) value;
        return value < i ? i - 1 : i;
    }
}
