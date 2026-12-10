package com.marrybye.aquaacrobatics.mixins.early.minecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.aquaacrobatics.entity.Pose;
import com.marrybye.aquaacrobatics.entity.player.IPlayerResizeable;
import com.marrybye.aquaacrobatics.util.math.MathHelperNew;

@SuppressWarnings("unused")
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Shadow
    @Final
    private Minecraft mc;

    private float eyeHeight;
    private float previousEyeHeight;
    private float entityEyeHeight;
    private float partialTicks;
    private float lastEyeHeightArg;

    @Inject(method = "orientCamera", at = @At("HEAD"))
    private void orientCamera(float partialTicks, CallbackInfo callbackInfo) {

        // field for passing on partialTicks, workaround as @ModifyVariable is unable to handle method arguments in
        // Mixin <0.8
        this.partialTicks = partialTicks;
    }

    @ModifyVariable(
        method = "orientCamera",
        at = @At(value = "FIELD", target = "net/minecraft/entity/EntityLivingBase.prevPosX:D", ordinal = 0),
        ordinal = 1)
    public float getEyeHeight(float eyeHeightArg) {
        Entity entity = this.mc.renderViewEntity;
        // Do not apply eye height patch if the camera is not a player, or if Random Patches is installed
        if (!(entity instanceof EntityPlayer)) {
            return eyeHeightArg;
        }

        IPlayerResizeable resizeable = (IPlayerResizeable) entity;
        Pose pose = resizeable.getPose();

        // Если мы в кастомной позиции (лежим, летим на элитрах или используем новый шифт в 1.5 блока)
        boolean customCamera = pose == Pose.SWIMMING || pose == Pose.FALL_FLYING
            || pose == Pose.SPIN_ATTACK
            || (pose == Pose.CROUCHING && resizeable.isResizingAllowed());

        // Когда кастомная камера, мы направляем оффсет в 0, так как реальная позиция камеры уже скорректирована в
        // yOffset
        float target = customCamera ? 0F : eyeHeightArg;
        this.entityEyeHeight = target;

        // Если аргумент камеры резко прыгнул (смена позы, при которой мы вручную сместили posY), сглаживаем это
        if (this.lastEyeHeightArg != eyeHeightArg) {
            float diff = eyeHeightArg - this.lastEyeHeightArg;
            this.lastEyeHeightArg = eyeHeightArg;

            // Срабатывает только на значительные прыжки (шифт или ползание)
            if (Math.abs(diff) > 0.05F) {
                this.eyeHeight += diff;
                this.previousEyeHeight += diff;
            }
        }

        return MathHelperNew.lerp(this.partialTicks, this.previousEyeHeight, this.eyeHeight);
    }

    @Inject(method = "updateRenderer", at = @At("TAIL"))
    public void updateRenderer(CallbackInfo callbackInfo) {

        this.interpolateHeight();
    }

    private void interpolateHeight() {

        this.previousEyeHeight = this.eyeHeight;
        this.eyeHeight += (this.entityEyeHeight - this.eyeHeight) * 0.5F;
    }
}
