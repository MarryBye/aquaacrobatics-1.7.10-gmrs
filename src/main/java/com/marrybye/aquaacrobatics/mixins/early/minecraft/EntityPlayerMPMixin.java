package com.marrybye.aquaacrobatics.mixins.early.minecraft;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.aquaacrobatics.entity.Pose;
import com.marrybye.aquaacrobatics.entity.player.IPlayerResizeable;
import com.mojang.authlib.GameProfile;

@SuppressWarnings("unused")
@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMPMixin extends EntityPlayer {

    public EntityPlayerMPMixin(World worldIn, GameProfile gameProfileIn) {

        super(worldIn, gameProfileIn);
    }

    @Inject(method = "onDeath", at = @At("TAIL"))
    public void onDeath(DamageSource cause, CallbackInfo callbackInfo) {

        // super method is never called where this is set in vanilla
        ((IPlayerResizeable) this).setPose(Pose.DYING);
        // temp fix just don't fucking do that because it keeps breaking everything with other mods
        // this.setSize(0.6F, 1.8F);
        // setsize might cause illegal stance actually

    }

    @Override
    public float getDefaultEyeHeight() {

        return 1.62F;
    }

    /**
     * The server has to report exactly the eye height the client renders its camera at, otherwise reach and ray
     * tracing silently disagree between both sides (most noticeable while sneaking and crawling).
     */
    @Override
    public float getEyeHeight() {

        IPlayerResizeable resizeable = (IPlayerResizeable) this;
        Pose pose = resizeable.getPose();
        // leave the standing eye height alone so mods writing to Entity#eyeHeight keep working
        return pose == Pose.STANDING ? super.getEyeHeight() : resizeable.getPoseYOffset(pose);
    }

    // Inject into onUpdate to ensure size is correct
    @Inject(method = "onUpdate", at = @At("TAIL"))
    public void onServerUpdate(CallbackInfo ci) {
        // going through #recalculateSize instead of #setSize keeps the tracked EntitySize in sync on the server too,
        // so #isResizingAllowed (and with it the crouching eye height) resolves the same way on both sides
        ((IPlayerResizeable) this).recalculateSize();
    }
}
