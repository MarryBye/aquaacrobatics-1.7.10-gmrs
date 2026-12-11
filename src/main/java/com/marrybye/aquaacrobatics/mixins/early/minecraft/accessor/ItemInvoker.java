package com.marrybye.aquaacrobatics.mixins.early.minecraft.accessor;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Item.class)
public interface ItemInvoker {

    @Invoker("getMovingObjectPositionFromPlayer")
    MovingObjectPosition aqua$getMovingObjectPosition(World world, EntityPlayer player, boolean useLiquids);
}
