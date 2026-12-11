package com.marrybye.aquaacrobatics.common.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

import com.marrybye.aquaacrobatics.config.ConfigHandler;

import cpw.mods.fml.common.IWorldGenerator;

public class AquaWorldGenerator implements IWorldGenerator {

    public static void init() {
        cpw.mods.fml.common.registry.GameRegistry.registerWorldGenerator(new AquaWorldGenerator(), 0);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator,
        IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != 0) return;
        if (ConfigHandler.oceanConfig == null || !ConfigHandler.oceanConfig.generateOceans) return;

        BiomeGenBase biome = world.getBiomeGenForCoords(chunkX * 16 + 8, chunkZ * 16 + 8);
        if (AquaBiomes.isOcean(biome)) {
            if (ConfigHandler.oceanConfig.generateMonuments && AquaBiomes.isDeep(biome)) {
                WorldGenMonument.tryGenerate(world, random, chunkX, chunkZ);
            }
            if (ConfigHandler.oceanConfig.generateCoral && AquaBiomes.isWarm(biome)) {
                WorldGenCoral.generate(world, random, chunkX, chunkZ);
            }
            if (ConfigHandler.oceanConfig.generateKelp && AquaBiomes.isCold(biome)) {
                WorldGenKelp.generate(world, random, chunkX, chunkZ);
            }
            if (ConfigHandler.oceanConfig.generateSeagrass) {
                WorldGenSeagrass.generate(world, random, chunkX, chunkZ);
            }
            if (ConfigHandler.oceanConfig.generateOceanRuins) {
                WorldGenOceanRuins.tryGenerate(world, random, chunkX, chunkZ);
            }
        }
        if (ConfigHandler.oceanConfig.generateBuriedTreasure
            && (AquaBiomes.isOcean(biome) || biome == BiomeGenBase.beach
                || biome == BiomeGenBase.coldBeach
                || biome == BiomeGenBase.stoneBeach)) {
            WorldGenBuriedTreasure.tryGenerate(world, random, chunkX, chunkZ);
        }
    }
}
