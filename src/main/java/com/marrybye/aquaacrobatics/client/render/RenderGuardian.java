package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.aquaacrobatics.client.model.ModelGuardian;
import com.marrybye.aquaacrobatics.common.entity.EntityGuardian;

public class RenderGuardian extends RenderLiving {

    private static final ResourceLocation NORMAL = new ResourceLocation(
        "aquaacrobatics:textures/entity/guardian/guardian.png");
    private static final ResourceLocation ELDER = new ResourceLocation(
        "aquaacrobatics:textures/entity/guardian/guardian_elder.png");

    public RenderGuardian() {
        super(new ModelGuardian(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityGuardian) entity).isElder() ? ELDER : NORMAL;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        if (((EntityGuardian) entity).isElder()) {
            GL11.glScalef(2.35F, 2.35F, 2.35F);
        }
    }
}
