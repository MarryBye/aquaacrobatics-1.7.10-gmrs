package com.marrybye.aquaacrobatics.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Small tropical fish model from the modern fish geometry (32x32 texture). */
public class ModelTropicalFish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer tail;
    private final ModelRenderer rightFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer topFin;

    public ModelTropicalFish() {
        textureWidth = 32;
        textureHeight = 32;

        body = new ModelRenderer(this, 0, 0);
        body.addBox(-1.0F, -1.5F, -3.0F, 2, 3, 6);
        body.setRotationPoint(0.0F, 22.0F, 0.0F);

        tail = new ModelRenderer(this, 22, -6);
        tail.addBox(0.0F, -1.5F, 0.0F, 0, 3, 6);
        tail.setRotationPoint(0.0F, 22.0F, 3.0F);

        rightFin = new ModelRenderer(this, 2, 16);
        rightFin.addBox(-2.0F, -1.0F, 0.0F, 2, 2, 0);
        rightFin.setRotationPoint(-1.0F, 22.5F, 0.0F);
        rightFin.rotateAngleY = 0.7853982F;

        leftFin = new ModelRenderer(this, 2, 12);
        leftFin.addBox(0.0F, -1.0F, 0.0F, 2, 2, 0);
        leftFin.setRotationPoint(1.0F, 22.5F, 0.0F);
        leftFin.rotateAngleY = -0.7853982F;

        topFin = new ModelRenderer(this, 10, -5);
        topFin.addBox(0.0F, -3.0F, 0.0F, 0, 3, 6);
        topFin.setRotationPoint(0.0F, 20.5F, -3.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        body.render(scale);
        tail.render(scale);
        rightFin.render(scale);
        leftFin.render(scale);
        topFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale, Entity entity) {
        float amplitude = entity != null && entity.isInWater() ? 1.0F : 1.5F;
        tail.rotateAngleY = -amplitude * 0.45F * (float) Math.sin(0.6F * ageInTicks);
    }
}
