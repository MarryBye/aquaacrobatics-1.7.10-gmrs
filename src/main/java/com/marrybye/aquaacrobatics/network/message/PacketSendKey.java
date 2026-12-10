package com.marrybye.aquaacrobatics.network.message;

import com.marrybye.aquaacrobatics.entity.Pose;
import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.aquaacrobatics.entity.player.IPlayerResizeable;
import com.marrybye.aquaacrobatics.network.ServerTaskQueue;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSendKey implements IMessage {

    public enum KeybindPacket {
        UNKNOWN,
        TOGGLE_CRAWLING,
        START_CRAWLING,
        STOP_CRAWLING
    }

    private KeybindPacket keybind = KeybindPacket.UNKNOWN;

    @Override
    public void fromBytes(ByteBuf buf) {
        int idx = buf.readInt();
        if (idx >= KeybindPacket.values().length) keybind = KeybindPacket.UNKNOWN;
        else keybind = KeybindPacket.values()[idx];
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(keybind.ordinal());
    }

    public PacketSendKey() {

    }

    public PacketSendKey(KeybindPacket keybind) {
        this.keybind = keybind;
    }

    public static class Handler implements IMessageHandler<PacketSendKey, IMessage> {

        @Override
        public IMessage onMessage(PacketSendKey message, MessageContext ctx) {
            return handle(message, ctx);
        }

        private IMessage handle(PacketSendKey message, MessageContext ctx) {
            final EntityPlayerMP playerEntity = ctx.getServerHandler().playerEntity;
            final KeybindPacket keybind = message.keybind;

            if (keybind == KeybindPacket.UNKNOWN) {
                return null;
            }

            // this runs on the netty event loop, and toggling crawling reads blocks from the world
            ServerTaskQueue.schedule(new Runnable() {

                @Override
                public void run() {
                    if (playerEntity.isDead || playerEntity.worldObj == null) {
                        return;
                    }

                    IPlayerResizeable resizeable = (IPlayerResizeable) playerEntity;
                    switch (keybind) {
                        case TOGGLE_CRAWLING:
                            resizeable.setForcingCrawling(!resizeable.isForcingCrawling());
                            break;
                        case START_CRAWLING:
                            resizeable.setForcingCrawling(true);
                            break;
                        case STOP_CRAWLING:
                            resizeable.setForcingCrawling(false);
                            break;
                        default:
                            break;
                    }
                }
            });

            return null;
        }
    }
}
