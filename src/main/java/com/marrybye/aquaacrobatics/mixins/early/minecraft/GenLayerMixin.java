package com.marrybye.aquaacrobatics.mixins.early.minecraft;

import net.minecraft.world.WorldType;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.aquaacrobatics.common.world.AquaBiomes;
import com.marrybye.aquaacrobatics.common.world.GenLayerAquaOceans;
import com.marrybye.aquaacrobatics.config.ConfigHandler;

@Mixin(GenLayer.class)
public class GenLayerMixin {

    @Inject(method = "initializeAllBiomeGenerators", require = 0, at = @At("RETURN"))
    private static void aqua$replaceOceans(long seed, WorldType type, CallbackInfoReturnable<GenLayer[]> callback) {
        if (!AquaBiomes.isInitialised()) return;
        if (ConfigHandler.oceanConfig != null && !ConfigHandler.oceanConfig.generateOceans) return;
        GenLayer[] layers = callback.getReturnValue();
        if (layers == null || layers.length < 3) return;
        GenLayer oceans = new GenLayerAquaOceans(seed, layers[0]);
        oceans.initWorldGenSeed(seed);
        GenLayer voronoi = new GenLayerVoronoiZoom(10L, oceans);
        voronoi.initWorldGenSeed(seed);
        layers[0] = oceans;
        layers[1] = voronoi;
        layers[2] = oceans;
    }
}
