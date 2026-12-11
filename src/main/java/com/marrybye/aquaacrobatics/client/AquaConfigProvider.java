package com.marrybye.aquaacrobatics.client;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.marrybye.aquaacrobatics.AquaAcrobatics;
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
            "config.aquaacrobatics.seagrass",
            "config.aquaacrobatics.seagrass.tooltip",
            () -> ConfigHandler.blocksConfig.seagrass,
            value -> ConfigHandler.blocksConfig.seagrass = value,
            false);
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
            false);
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

        builder.onSave(() -> ConfigurationManager.save(ConfigHandler.class));
    }
}
