package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.marrybye.aquaacrobatics.client.model.ModelDrowned;

public class RenderDrowned extends RenderBiped {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "aquaacrobatics:textures/entity/zombie/drowned.png");

    public RenderDrowned() {
        super(new ModelDrowned(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected void preRenderCallback(net.minecraft.entity.EntityLivingBase entity, float partialTicks) {}
}
