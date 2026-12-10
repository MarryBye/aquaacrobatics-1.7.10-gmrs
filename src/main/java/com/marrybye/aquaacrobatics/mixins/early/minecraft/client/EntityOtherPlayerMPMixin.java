package com.marrybye.aquaacrobatics.mixins.early.minecraft.client;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.authlib.GameProfile;

@Mixin(EntityOtherPlayerMP.class)
public abstract class EntityOtherPlayerMPMixin extends AbstractClientPlayer {

    public EntityOtherPlayerMPMixin(World p_i45074_1_, GameProfile p_i45074_2_) {
        super(p_i45074_1_, p_i45074_2_);
    }

    /**
     * Pins yOffset for remote players to 0.0F after AbstractClientPlayer#onUpdate is called.
     *
     * A remote player's posY is the feet position sent by the server, so yOffset has to stay 0 - unlike the local
     * player, where posY is the eye position and yOffset carries the camera offset. This is only a safety net now
     * that EntityPlayerMixin#updatePose no longer touches yOffset for anything but the local player; on its own it
     * cannot repair a shifted posY, which is what used to make remote players jitter up and down.
     */
    @Inject(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "net/minecraft/client/entity/AbstractClientPlayer.onUpdate ()V",
            shift = At.Shift.AFTER))
    private void onUpdated(CallbackInfo ci) {
        this.yOffset = 0.0F; // Prevent height desync for remote players
    }
}
