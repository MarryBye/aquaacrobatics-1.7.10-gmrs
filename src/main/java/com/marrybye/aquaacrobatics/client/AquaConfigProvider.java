package com.marrybye.aquaacrobatics.client;

import java.util.ArrayList;
import java.util.List;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.marrybye.aquaacrobatics.AquaAcrobatics;
import com.marrybye.aquaacrobatics.biome.BiomeWaterFogColors;
import com.marrybye.aquaacrobatics.client.handler.FogHandler;
import com.marrybye.aquaacrobatics.config.ConfigHandler;
import com.marrybye.aquaacrobatics.config.ConfigHandler.PlayerBlockCollisions;
import com.marrybye.configui.api.ConfigCategory;
import com.marrybye.configui.api.ConfigScreenBuilder;
import com.marrybye.configui.api.ConfigScreenProvider;
import com.marrybye.configui.ui.UiIcons;

public class AquaConfigProvider implements ConfigScreenProvider {

    @Override
    public String getModId() {
        return AquaAcrobatics.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.aquaacrobatics.title";
    }

    @Override
    public void build(ConfigScreenBuilder builder) {
        ConfigCategory general = builder.category("general", "config.aquaacrobatics.category.general", UiIcons.BOOK);
        builder.enumCycle(
            general,
            "config.aquaacrobatics.playerBlockCollisions",
            "config.aquaacrobatics.playerBlockCollisions.tooltip",
            () -> ConfigHandler.playerBlockCollisions,
            value -> ConfigHandler.playerBlockCollisions = value,
            PlayerBlockCollisions.APPROXIMATE,
            PlayerBlockCollisions.values());

        ConfigCategory movement = builder
            .category("movement", "config.aquaacrobatics.category.movement", UiIcons.FEATHER);
        builder.bool(
            movement,
            "config.aquaacrobatics.easyElytraTakeoff",
            "config.aquaacrobatics.easyElytraTakeoff.tooltip",
            () -> ConfigHandler.movementConfig.easyElytraTakeoff,
            value -> ConfigHandler.movementConfig.easyElytraTakeoff = value,
            true);
        builder.bool(
            movement,
            "config.aquaacrobatics.noDoubleTapSprinting",
            "config.aquaacrobatics.noDoubleTapSprinting.tooltip",
            () -> ConfigHandler.movementConfig.noDoubleTapSprinting,
            value -> ConfigHandler.movementConfig.noDoubleTapSprinting = value,
            false);
        builder.bool(
            movement,
            "config.aquaacrobatics.sidewaysSprinting",
            "config.aquaacrobatics.sidewaysSprinting.tooltip",
            () -> ConfigHandler.movementConfig.sidewaysSprinting,
            value -> ConfigHandler.movementConfig.sidewaysSprinting = value,
            false);
        builder.bool(
            movement,
            "config.aquaacrobatics.sidewaysSwimming",
            "config.aquaacrobatics.sidewaysSwimming.tooltip",
            () -> ConfigHandler.movementConfig.sidewaysSwimming,
            value -> ConfigHandler.movementConfig.sidewaysSwimming = value,
            false);
        builder.bool(
            movement,
            "config.aquaacrobatics.enableCrawling",
            "config.aquaacrobatics.enableCrawling.tooltip",
            () -> ConfigHandler.movementConfig.enableCrawling,
            value -> ConfigHandler.movementConfig.enableCrawling = value,
            true);
        builder.bool(
            movement,
            "config.aquaacrobatics.enableToggleCrawling",
            "config.aquaacrobatics.enableToggleCrawling.tooltip",
            () -> ConfigHandler.movementConfig.enableToggleCrawling,
            value -> ConfigHandler.movementConfig.enableToggleCrawling = value,
            true);
        builder.bool(
            movement,
            "config.aquaacrobatics.newProjectileBehavior",
            "config.aquaacrobatics.newProjectileBehavior.tooltip",
            () -> ConfigHandler.movementConfig.newProjectileBehavior,
            value -> ConfigHandler.movementConfig.newProjectileBehavior = value,
            false);
        builder.bool(
            movement,
            "config.aquaacrobatics.newClimbingBehavior",
            "config.aquaacrobatics.newClimbingBehavior.tooltip",
            () -> ConfigHandler.movementConfig.newClimbingBehavior,
            value -> ConfigHandler.movementConfig.newClimbingBehavior = value,
            false);
        builder.bool(
            movement,
            "config.aquaacrobatics.effectsWhileCrawling",
            "config.aquaacrobatics.effectsWhileCrawling.tooltip",
            () -> ConfigHandler.movementConfig.effectsWhileCrawling,
            value -> ConfigHandler.movementConfig.effectsWhileCrawling = value,
            true);

        ConfigCategory water = builder.category("water", "config.aquaacrobatics.category.water", UiIcons.BUCKET_WATER);
        builder.bool(
            water,
            "config.aquaacrobatics.brighterWater",
            "config.aquaacrobatics.brighterWater.tooltip",
            () -> ConfigHandler.blocksConfig.brighterWater,
            value -> ConfigHandler.blocksConfig.brighterWater = value,
            true);
        builder.bool(
            water,
            "config.aquaacrobatics.newWaterColors",
            "config.aquaacrobatics.newWaterColors.tooltip",
            () -> ConfigHandler.blocksConfig.newWaterColors,
            value -> ConfigHandler.blocksConfig.newWaterColors = value,
            true);
        builder.bool(
            water,
            "config.aquaacrobatics.newWaterFog",
            "config.aquaacrobatics.newWaterFog.tooltip",
            () -> ConfigHandler.blocksConfig.newWaterFog,
            value -> ConfigHandler.blocksConfig.newWaterFog = value,
            true);

        ConfigCategory misc = builder.category("misc", "config.aquaacrobatics.category.misc", UiIcons.PAPER);
        builder.bool(
            misc,
            "config.aquaacrobatics.slowAirReplenish",
            "config.aquaacrobatics.slowAirReplenish.tooltip",
            () -> ConfigHandler.miscellaneousConfig.slowAirReplenish,
            value -> ConfigHandler.miscellaneousConfig.slowAirReplenish = value,
            false);
        builder.bool(
            misc,
            "config.aquaacrobatics.sneakingForParrots",
            "config.aquaacrobatics.sneakingForParrots.tooltip",
            () -> ConfigHandler.miscellaneousConfig.sneakingForParrots,
            value -> ConfigHandler.miscellaneousConfig.sneakingForParrots = value,
            false);
        builder.bool(
            misc,
            "config.aquaacrobatics.eatingAnimation",
            "config.aquaacrobatics.eatingAnimation.tooltip",
            () -> ConfigHandler.miscellaneousConfig.eatingAnimation,
            value -> ConfigHandler.miscellaneousConfig.eatingAnimation = value,
            true);
        builder.bool(
            misc,
            "config.aquaacrobatics.bubbleColumns",
            "config.aquaacrobatics.bubbleColumns.tooltip",
            () -> ConfigHandler.miscellaneousConfig.bubbleColumns,
            value -> ConfigHandler.miscellaneousConfig.bubbleColumns = value,
            false);
        builder.bool(
            misc,
            "config.aquaacrobatics.floatingItems",
            "config.aquaacrobatics.floatingItems.tooltip",
            () -> ConfigHandler.miscellaneousConfig.floatingItems,
            value -> ConfigHandler.miscellaneousConfig.floatingItems = value,
            true);
        builder.string(
            misc,
            "config.aquaacrobatics.customBiomeWaterColors",
            "config.aquaacrobatics.customBiomeWaterColors.tooltip",
            () -> join(ConfigHandler.miscellaneousConfig.customBiomeWaterColors),
            value -> ConfigHandler.miscellaneousConfig.customBiomeWaterColors = split(value),
            "");
        builder.string(
            misc,
            "config.aquaacrobatics.providerFogBlacklist",
            "config.aquaacrobatics.providerFogBlacklist.tooltip",
            () -> join(ConfigHandler.miscellaneousConfig.providerFogBlacklist),
            value -> ConfigHandler.miscellaneousConfig.providerFogBlacklist = split(value),
            "thebetweenlands.common.world.WorldProviderBetweenlands");
        builder.integer(
            misc,
            "config.aquaacrobatics.boatId",
            "config.aquaacrobatics.boatId.tooltip",
            () -> ConfigHandler.miscellaneousConfig.BoatId,
            value -> ConfigHandler.miscellaneousConfig.BoatId = value,
            29,
            0,
            31);
        builder.integer(
            misc,
            "config.aquaacrobatics.poseId",
            "config.aquaacrobatics.poseId.tooltip",
            () -> ConfigHandler.miscellaneousConfig.poseId,
            value -> ConfigHandler.miscellaneousConfig.poseId = value,
            30,
            0,
            31);
        builder.integer(
            misc,
            "config.aquaacrobatics.crawlingId",
            "config.aquaacrobatics.crawlingId.tooltip",
            () -> ConfigHandler.miscellaneousConfig.CrawlingId,
            value -> ConfigHandler.miscellaneousConfig.CrawlingId = value,
            31,
            0,
            31);

        ConfigCategory ocean = builder.category("ocean", "config.aquaacrobatics.category.ocean", UiIcons.BUCKET_WATER);
        builder.bool(
            ocean,
            "config.aquaacrobatics.generateOceans",
            "config.aquaacrobatics.generateOceans.tooltip",
            () -> ConfigHandler.oceanConfig.generateOceans,
            value -> ConfigHandler.oceanConfig.generateOceans = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.generateCoral",
            "config.aquaacrobatics.generateCoral.tooltip",
            () -> ConfigHandler.oceanConfig.generateCoral,
            value -> ConfigHandler.oceanConfig.generateCoral = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.generateKelp",
            "config.aquaacrobatics.generateKelp.tooltip",
            () -> ConfigHandler.oceanConfig.generateKelp,
            value -> ConfigHandler.oceanConfig.generateKelp = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.generateSeagrass",
            "config.aquaacrobatics.generateSeagrass.tooltip",
            () -> ConfigHandler.oceanConfig.generateSeagrass,
            value -> ConfigHandler.oceanConfig.generateSeagrass = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.generateMonuments",
            "config.aquaacrobatics.generateMonuments.tooltip",
            () -> ConfigHandler.oceanConfig.generateMonuments,
            value -> ConfigHandler.oceanConfig.generateMonuments = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.generateBuriedTreasure",
            "config.aquaacrobatics.generateBuriedTreasure.tooltip",
            () -> ConfigHandler.oceanConfig.generateBuriedTreasure,
            value -> ConfigHandler.oceanConfig.generateBuriedTreasure = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.generateOceanRuins",
            "config.aquaacrobatics.generateOceanRuins.tooltip",
            () -> ConfigHandler.oceanConfig.generateOceanRuins,
            value -> ConfigHandler.oceanConfig.generateOceanRuins = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.spawnFish",
            "config.aquaacrobatics.spawnFish.tooltip",
            () -> ConfigHandler.oceanConfig.spawnFish,
            value -> ConfigHandler.oceanConfig.spawnFish = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.spawnDrowned",
            "config.aquaacrobatics.spawnDrowned.tooltip",
            () -> ConfigHandler.oceanConfig.spawnDrowned,
            value -> ConfigHandler.oceanConfig.spawnDrowned = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.spawnGuardians",
            "config.aquaacrobatics.spawnGuardians.tooltip",
            () -> ConfigHandler.oceanConfig.spawnGuardians,
            value -> ConfigHandler.oceanConfig.spawnGuardians = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.enableTrident",
            "config.aquaacrobatics.enableTrident.tooltip",
            () -> ConfigHandler.oceanConfig.enableTrident,
            value -> ConfigHandler.oceanConfig.enableTrident = value,
            true);
        builder.bool(
            ocean,
            "config.aquaacrobatics.enableConduit",
            "config.aquaacrobatics.enableConduit.tooltip",
            () -> ConfigHandler.oceanConfig.enableConduit,
            value -> ConfigHandler.oceanConfig.enableConduit = value,
            true);

        ConfigCategory fluidlog = builder.category("fluidlog", "config.aquaacrobatics.category.fluidlog", UiIcons.MAP);
        builder.bool(
            fluidlog,
            "config.aquaacrobatics.fluidlogEnabled",
            "config.aquaacrobatics.fluidlogEnabled.tooltip",
            () -> ConfigHandler.fluidlogConfig.enabled,
            value -> ConfigHandler.fluidlogConfig.enabled = value,
            true);
        builder.bool(
            fluidlog,
            "config.aquaacrobatics.fluidlogRender",
            "config.aquaacrobatics.fluidlogRender.tooltip",
            () -> ConfigHandler.fluidlogConfig.renderWater,
            value -> ConfigHandler.fluidlogConfig.renderWater = value,
            true);
        builder.bool(
            fluidlog,
            "config.aquaacrobatics.fluidlogFarms",
            "config.aquaacrobatics.fluidlogFarms.tooltip",
            () -> ConfigHandler.fluidlogConfig.farmlandHydration,
            value -> ConfigHandler.fluidlogConfig.farmlandHydration = value,
            true);
        builder.string(
            fluidlog,
            "config.aquaacrobatics.fluidlogExtraBlocks",
            "config.aquaacrobatics.fluidlogExtraBlocks.tooltip",
            () -> join(ConfigHandler.fluidlogConfig.extraBlocks),
            value -> ConfigHandler.fluidlogConfig.extraBlocks = split(value),
            "");

        ConfigCategory integration = builder
            .category("integration", "config.aquaacrobatics.category.integration", UiIcons.HOPPER);
        builder.bool(
            integration,
            "config.aquaacrobatics.ae2Integration",
            "config.aquaacrobatics.ae2Integration.tooltip",
            () -> ConfigHandler.integrationConfig.ae2Integration,
            value -> ConfigHandler.integrationConfig.ae2Integration = value,
            true);
        builder.bool(
            integration,
            "config.aquaacrobatics.morphIntegration",
            "config.aquaacrobatics.morphIntegration.tooltip",
            () -> ConfigHandler.integrationConfig.morphIntegration,
            value -> ConfigHandler.integrationConfig.morphIntegration = value,
            true);
        builder.bool(
            integration,
            "config.aquaacrobatics.hatsIntegration",
            "config.aquaacrobatics.hatsIntegration.tooltip",
            () -> ConfigHandler.integrationConfig.hatsIntegration,
            value -> ConfigHandler.integrationConfig.hatsIntegration = value,
            true);
        builder.bool(
            integration,
            "config.aquaacrobatics.efrIntegration",
            "config.aquaacrobatics.efrIntegration.tooltip",
            () -> ConfigHandler.integrationConfig.efrIntegration,
            value -> ConfigHandler.integrationConfig.efrIntegration = value,
            true);

        builder.onSave(() -> {
            ConfigurationManager.save(ConfigHandler.class);
            BiomeWaterFogColors.recomputeColors();
            FogHandler.recomputeBlacklist();
        });
    }

    private static String join(String[] entries) {
        if (entries == null || entries.length == 0) return "";
        StringBuilder text = new StringBuilder();
        for (String entry : entries) {
            if (entry == null || entry.trim()
                .isEmpty()) continue;
            if (text.length() > 0) text.append("; ");
            text.append(entry.trim());
        }
        return text.toString();
    }

    private static String[] split(String text) {
        if (text == null || text.trim()
            .isEmpty()) {
            return new String[0];
        }

        String[] parts = text.split(";");
        List<String> entries = new ArrayList<String>();
        for (String part : parts) {
            String entry = part.trim();
            if (!entry.isEmpty()) entries.add(entry);
        }
        return entries.toArray(new String[0]);
    }
}
