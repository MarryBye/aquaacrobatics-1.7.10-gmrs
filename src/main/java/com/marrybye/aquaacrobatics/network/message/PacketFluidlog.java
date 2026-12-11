package com.marrybye.aquaacrobatics.network.message;

import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketFluidlog implements IMessage {

    private int x;
    private int y;
    private int z;
    private int level;

    public PacketFluidlog() {}

    public PacketFluidlog(int x, int y, int z, int level) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.level = level;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        level = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        buf.writeInt(level);
    }

    /**
     * The packet is delivered on the network thread. The update is queued and applied from the client tick, where
     * touching the world and the chunk renderer is safe.
     */
    public static class Handler implements IMessageHandler<PacketFluidlog, IMessage> {

        @Override
        public IMessage onMessage(PacketFluidlog message, MessageContext ctx) {
            if (ctx.side.isClient()) {
                FluidlogManager.queueClientUpdate(message.x, message.y, message.z, message.level);
            }
            return null;
        }
    }
}
