package com.marrybye.aquaacrobatics;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.marrybye.aquaacrobatics.biome.BiomeWaterFogColors;
import com.marrybye.aquaacrobatics.config.ConfigHandler;
import com.marrybye.aquaacrobatics.handler.CommonHandler;
import com.marrybye.aquaacrobatics.integration.IntegrationManager;
import com.marrybye.aquaacrobatics.integration.hats.HatsIntegration;
import com.marrybye.aquaacrobatics.network.NetworkHandler;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

@EventBusSubscriber
public class CommonProxy {

    private boolean needNetworking() {
        return ConfigHandler.MovementConfig.enableToggleCrawling || ConfigHandler.fluidlogConfig == null
            || ConfigHandler.fluidlogConfig.enabled;
    }

    public void onPreInit(FMLPreInitializationEvent event) {
        try {
            com.gtnewhorizon.gtnhlib.config.ConfigurationManager.registerConfig(ConfigHandler.class);
        } catch (com.gtnewhorizon.gtnhlib.config.ConfigException e) {
            throw new RuntimeException(e);
        }
        IntegrationManager.loadCompat();
        if (needNetworking()) NetworkHandler.registerMessages(AquaAcrobatics.MODID);

        com.marrybye.aquaacrobatics.common.block.ModBlocks.init();
        cpw.mods.fml.common.registry.GameRegistry.registerTileEntity(
            com.marrybye.aquaacrobatics.common.block.TileEntityConduit.class,
            "aquaacrobatics.conduit");
        com.marrybye.aquaacrobatics.common.item.ModItems.init();
        com.marrybye.aquaacrobatics.common.enchantment.ModEnchantments.init();
        com.marrybye.aquaacrobatics.common.entity.ModEntities.init();
        com.marrybye.aquaacrobatics.common.world.AquaBiomes.init();
        com.marrybye.aquaacrobatics.common.world.AquaWorldGenerator.init();
        com.marrybye.aquaacrobatics.common.fluid.FluidlogManager.init();

        MinecraftForge.EVENT_BUS.register(new CommonHandler());
        MinecraftForge.EVENT_BUS.register(new CrawlHandler());
        MinecraftForge.EVENT_BUS.register(new com.marrybye.aquaacrobatics.common.enchantment.TridentHandler());
        com.marrybye.aquaacrobatics.common.fluid.FluidlogEventHandler fluidlogEvents = new com.marrybye.aquaacrobatics.common.fluid.FluidlogEventHandler();
        MinecraftForge.EVENT_BUS.register(fluidlogEvents);
        cpw.mods.fml.common.FMLCommonHandler.instance()
            .bus()
            .register(fluidlogEvents);
    }

    public void onInit(FMLInitializationEvent event) {
        com.marrybye.aquaacrobatics.common.AquaRecipes.init();
    }

    public void onMappings() {

    }

    public void onPostInit(FMLPostInitializationEvent event) {

        if (IntegrationManager.isHatsEnabled()) {

            HatsIntegration.register();
        }

        BiomeWaterFogColors.recomputeColors();
    }

    public class CrawlHandler {

        @SubscribeEvent
        public void onPlayerJump(LivingEvent.LivingJumpEvent event) {
            // Cancel crawl if they jump is not needed since we want to disable jump while crawling at movement level.
            // Or if we want to cancel the event entirely here:
            // Well, jump event is fired *after* jumping in 1.7.10, so cancelling here might not stop the jump.
        }
    }

}
