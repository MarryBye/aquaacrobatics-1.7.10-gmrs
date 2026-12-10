package com.marrybye.aquaacrobatics.proxy;

import com.marrybye.aquaacrobatics.entity.player.IPlayerResizeable;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.aquaacrobatics.AquaAcrobatics;
import com.marrybye.aquaacrobatics.biome.BiomeWaterFogColors;
import com.marrybye.aquaacrobatics.config.ConfigHandler;
import com.marrybye.aquaacrobatics.handler.CommonHandler;
import com.marrybye.aquaacrobatics.integration.IntegrationManager;
import com.marrybye.aquaacrobatics.integration.hats.HatsIntegration;
import com.marrybye.aquaacrobatics.network.NetworkHandler;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

@EventBusSubscriber
public class CommonProxy {

    private boolean needNetworking() {
        return ConfigHandler.MovementConfig.enableToggleCrawling;
    }

    public void onPreInit(FMLPreInitializationEvent event) {
        IntegrationManager.loadCompat();
        if (needNetworking()) NetworkHandler.registerMessages(AquaAcrobatics.MODID);
        MinecraftForge.EVENT_BUS.register(new CommonHandler());
        MinecraftForge.EVENT_BUS.register(new CrawlHandler());

    }

    public void onInit(FMLInitializationEvent event) {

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
