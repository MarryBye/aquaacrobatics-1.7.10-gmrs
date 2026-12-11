package com.marrybye.aquaacrobatics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

import com.marrybye.aquaacrobatics.client.handler.AirMeterHandler;
import com.marrybye.aquaacrobatics.client.handler.FogHandler;
import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;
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
        super.onPreInit(event);
        com.marrybye.configui.api.ConfigUiRegistry
            .register(new com.marrybye.aquaacrobatics.client.AquaConfigProvider());
        registerRenderers();
        MinecraftForge.EVENT_BUS.register(new AirMeterHandler());
        MinecraftForge.EVENT_BUS.register(new FogHandler());
        MinecraftForge.EVENT_BUS.register(new com.marrybye.aquaacrobatics.client.render.FluidlogRenderer());
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @Override
    public void onInit(FMLInitializationEvent event) {
        Keybindings.register();
    }

    private void registerRenderers() {
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
            com.marrybye.aquaacrobatics.common.entity.EntityAquaFish.class,
            new com.marrybye.aquaacrobatics.client.render.RenderAquaFish());
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
            com.marrybye.aquaacrobatics.common.entity.EntityDrowned.class,
            new com.marrybye.aquaacrobatics.client.render.RenderDrowned());
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
            com.marrybye.aquaacrobatics.common.entity.EntityGuardian.class,
            new com.marrybye.aquaacrobatics.client.render.RenderGuardian());
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
            com.marrybye.aquaacrobatics.common.entity.EntityThrownTrident.class,
            new com.marrybye.aquaacrobatics.client.render.RenderThrownTrident());
        net.minecraftforge.client.MinecraftForgeClient.registerItemRenderer(
            com.marrybye.aquaacrobatics.common.item.ModItems.trident,
            new com.marrybye.aquaacrobatics.client.render.RenderTridentItem());
        net.minecraftforge.client.MinecraftForgeClient.registerItemRenderer(
            net.minecraft.item.Item.getItemFromBlock(com.marrybye.aquaacrobatics.common.block.ModBlocks.conduit),
            new com.marrybye.aquaacrobatics.client.render.RenderConduitItem());
        com.marrybye.aquaacrobatics.common.block.AquaRenderTypes.seaPickle = cpw.mods.fml.client.registry.RenderingRegistry
            .getNextAvailableRenderId();
        com.marrybye.aquaacrobatics.common.block.AquaRenderTypes.bubbleColumn = cpw.mods.fml.client.registry.RenderingRegistry
            .getNextAvailableRenderId();
        com.marrybye.aquaacrobatics.common.block.AquaRenderTypes.conduit = cpw.mods.fml.client.registry.RenderingRegistry
            .getNextAvailableRenderId();
        cpw.mods.fml.client.registry.RenderingRegistry
            .registerBlockHandler(new com.marrybye.aquaacrobatics.client.render.RenderSeaPickle());
        cpw.mods.fml.client.registry.RenderingRegistry
            .registerBlockHandler(new com.marrybye.aquaacrobatics.client.render.RenderBubbleColumn());
        cpw.mods.fml.client.registry.RenderingRegistry
            .registerBlockHandler(new com.marrybye.aquaacrobatics.client.render.RenderConduitBlock());
        cpw.mods.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
            com.marrybye.aquaacrobatics.common.block.TileEntityConduit.class,
            new com.marrybye.aquaacrobatics.client.render.RenderConduit());
    }

    @Override
    public void onMappings() {
        if (OptifineHelper.isOFPresent) {
            OptifineHelper.reloadBlockAliases();
        }
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event.world != null && event.world.isRemote) {
            FluidlogManager.clearClientUpdates();
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        FluidlogManager.applyClientUpdates(Minecraft.getMinecraft().theWorld);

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
