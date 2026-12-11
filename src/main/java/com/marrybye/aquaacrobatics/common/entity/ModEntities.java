package com.marrybye.aquaacrobatics.common.entity;

import com.marrybye.aquaacrobatics.AquaAcrobatics;

import cpw.mods.fml.common.registry.EntityRegistry;

public final class ModEntities {

    private ModEntities() {}

    public static void init() {
        int id = 0;
        EntityRegistry.registerModEntity(EntityAquaFish.class, "aqua_fish", id++, AquaAcrobatics.instance, 64, 3, true);
        EntityRegistry.registerModEntity(EntityDrowned.class, "drowned", id++, AquaAcrobatics.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityGuardian.class, "guardian", id++, AquaAcrobatics.instance, 80, 3, true);
        EntityRegistry
            .registerModEntity(EntityThrownTrident.class, "thrown_trident", id++, AquaAcrobatics.instance, 64, 3, true);
    }
}
