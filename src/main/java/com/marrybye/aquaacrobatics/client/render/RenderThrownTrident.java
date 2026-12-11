package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.aquaacrobatics.client.model.ModelTrident;

public class RenderThrownTrident extends Render {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "aquaacrobatics:textures/entity/trident/trident.png");
    private final ModelTrident model = new ModelTrident();

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glRotatef(
            entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90.0F,
            0.0F,
            1.0F,
            0.0F);
        GL11.glRotatef(
            entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks + 90.0F,
            0.0F,
            0.0F,
            1.0F);
        bindEntityTexture(entity);
        model.render(entity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
