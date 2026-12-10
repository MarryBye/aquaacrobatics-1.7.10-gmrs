package com.marrybye.aquaacrobatics.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.MinecraftForge;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.marrybye.aquaacrobatics.client.handler.AirMeterHandler;
import com.marrybye.aquaacrobatics.client.handler.FogHandler;
import com.marrybye.aquaacrobatics.config.ConfigHandler;
import com.marrybye.aquaacrobatics.entity.player.IPlayerResizeable;
import com.marrybye.aquaacrobatics.network.NetworkHandler;
import com.marrybye.aquaacrobatics.network.message.PacketSendKey;
import com.marrybye.aquaacrobatics.optifine.OptifineHelper;
import com.marrybye.aquaacrobatics.util.Keybindings;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

@SuppressWarnings("unused")
public class ClientProxy extends CommonProxy {

    private boolean wasCrawlKeyDown = false;

    @Override
    public void onPreInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(ConfigHandler.class);
        } catch (ConfigException e) {
            throw new RuntimeException(e);
        }
        super.onPreInit(event);
        com.marrybye.configui.api.ConfigUiRegistry
            .register(new com.marrybye.aquaacrobatics.client.AquaConfigProvider());
        MinecraftForge.EVENT_BUS.register(new AirMeterHandler());
        MinecraftForge.EVENT_BUS.register(new FogHandler());
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @Override
    public void onInit(FMLInitializationEvent event) {
        Keybindings.register();
    }

    @Override
    public void onMappings() {
        if (OptifineHelper.isOFPresent) {
            OptifineHelper.reloadBlockAliases();
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        if (ConfigHandler.MovementConfig.enableToggleCrawling) {
            boolean isCrawlKeyDown = Keybindings.forceCrawling.getIsKeyPressed();

            if (isCrawlKeyDown != wasCrawlKeyDown) {
                wasCrawlKeyDown = isCrawlKeyDown;

                IPlayerResizeable player = (IPlayerResizeable) Minecraft.getMinecraft().thePlayer;
                if (player != null) {
                    if (isCrawlKeyDown) {
                        if (player.canForceCrawling()) {
                            NetworkHandler.INSTANCE
                                .sendToServer(new PacketSendKey(PacketSendKey.KeybindPacket.START_CRAWLING));
                        } else {
                            ((EntityPlayerSP) player).addChatMessage(
                                new ChatComponentTranslation("chat.aquaacrobatics.cannot_toggle_crawling"));
                        }
                    } else {
                        NetworkHandler.INSTANCE
                            .sendToServer(new PacketSendKey(PacketSendKey.KeybindPacket.STOP_CRAWLING));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onKeyPress(InputEvent.KeyInputEvent event) {
        // Handled in onClientTick instead to properly detect key release
    }

    @Override
    public void onPostInit(FMLPostInitializationEvent event) {
        super.onPostInit(event);
        FogHandler.recomputeBlacklist();
    }

}
