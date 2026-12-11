package com.marrybye.aquaacrobatics.common.block;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/** Client animation state for the conduit block. */
public class TileEntityConduit extends TileEntity {

    public int ticks;
    public boolean active;
    public int animationPhase;

    @Override
    public void updateEntity() {
        ticks++;
        if (ticks % 20 == 0) {
            active = BlockConduit.isFrameComplete(worldObj, xCoord, yCoord, zCoord);
        }
        animationPhase = ticks / 66 % 3;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Ticks", ticks);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        ticks = tag.getInteger("Ticks");
    }
}
