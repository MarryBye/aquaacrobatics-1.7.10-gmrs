package com.marrybye.aquaacrobatics.common.world;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeManager;

import com.marrybye.aquaacrobatics.AquaAcrobatics;

public final class AquaBiomes {

    public static BiomeGenBase warmOcean;
    public static BiomeGenBase lukewarmOcean;
    public static BiomeGenBase coldOcean;
    public static BiomeGenBase frozenOcean;
    public static BiomeGenBase deepWarmOcean;
    public static BiomeGenBase deepLukewarmOcean;
    public static BiomeGenBase deepColdOcean;
    public static BiomeGenBase deepFrozenOcean;

    private static boolean initialised;

    private AquaBiomes() {}

    public static void init() {
        if (initialised) return;

        int[] ids = allocateIds(8);
        if (ids == null) {
            AquaAcrobatics.LOGGER
                .error("Not enough free biome ids for the modern ocean biomes; ocean generation is disabled.");
            return;
        }
        initialised = true;

        warmOcean = register(ids[0], "Warm Ocean", 1.0F, false, false);
        lukewarmOcean = register(ids[1], "Lukewarm Ocean", 0.7F, false, false);
        coldOcean = register(ids[2], "Cold Ocean", 0.3F, false, false);
        frozenOcean = register(ids[3], "Frozen Ocean", 0.2F, false, true);
        deepWarmOcean = register(ids[4], "Deep Warm Ocean", 1.0F, true, false);
        deepLukewarmOcean = register(ids[5], "Deep Lukewarm Ocean", 0.7F, true, false);
        deepColdOcean = register(ids[6], "Deep Cold Ocean", 0.3F, true, false);
        deepFrozenOcean = register(ids[7], "Deep Frozen Ocean", 0.2F, true, true);

        for (BiomeGenBase biome : new BiomeGenBase[] { warmOcean, lukewarmOcean, coldOcean, frozenOcean, deepWarmOcean,
            deepLukewarmOcean, deepColdOcean, deepFrozenOcean }) {
            if (!BiomeManager.oceanBiomes.contains(biome)) BiomeManager.oceanBiomes.add(biome);
            if (biome instanceof BiomeGenAquaOcean) {
                BiomeGenAquaOcean ocean = (BiomeGenAquaOcean) biome;
                ocean.addWaterCreature(com.marrybye.aquaacrobatics.common.entity.EntityAquaFish.class, 10, 1, 3);
                ocean.addWaterCreature(com.marrybye.aquaacrobatics.common.entity.EntityDrowned.class, 1, 1, 1);
                if (ocean.isDeep()) {
                    ocean.addWaterCreature(com.marrybye.aquaacrobatics.common.entity.EntityGuardian.class, 1, 1, 1);
                }
            }
        }
    }

    private static BiomeGenBase register(int id, String name, float temperature, boolean deep, boolean frozen) {
        return new BiomeGenAquaOcean(id, name, temperature, deep, frozen);
    }

    private static int[] allocateIds(int count) {
        int[] ids = new int[count];
        int found = 0;
        for (int id = 200; id < 256 && found < count; id++) {
            if (BiomeGenBase.getBiome(id) == null) ids[found++] = id;
        }
        return found == count ? ids : null;
    }

    public static boolean isOcean(BiomeGenBase biome) {
        if (biome == null) return false;
        return biome == warmOcean || biome == lukewarmOcean
            || biome == coldOcean
            || biome == frozenOcean
            || biome == deepWarmOcean
            || biome == deepLukewarmOcean
            || biome == deepColdOcean
            || biome == deepFrozenOcean;
    }

    public static boolean isDeep(BiomeGenBase biome) {
        return biome == deepWarmOcean || biome == deepLukewarmOcean
            || biome == deepColdOcean
            || biome == deepFrozenOcean;
    }

    public static boolean isWarm(BiomeGenBase biome) {
        return biome == warmOcean || biome == lukewarmOcean || biome == deepWarmOcean || biome == deepLukewarmOcean;
    }

    public static boolean isCold(BiomeGenBase biome) {
        return biome == coldOcean || biome == frozenOcean || biome == deepColdOcean || biome == deepFrozenOcean;
    }

    public static boolean isFrozen(BiomeGenBase biome) {
        return biome == frozenOcean || biome == deepFrozenOcean;
    }

    public static boolean isInitialised() {
        return initialised;
    }
}
