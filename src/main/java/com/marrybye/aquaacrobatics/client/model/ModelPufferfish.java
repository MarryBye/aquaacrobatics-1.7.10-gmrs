package com.marrybye.aquaacrobatics.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Small/default pufferfish model from the modern fish geometry (32x32 texture). */
public class ModelPufferfish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer rightEye;
    private final ModelRenderer leftEye;
    private final ModelRenderer backFin;
    private final ModelRenderer rightFin;
    private final ModelRenderer leftFin;

    public ModelPufferfish() {
        textureWidth = 32;
        textureHeight = 32;

        body = new ModelRenderer(this, 0, 27);
        body.addBox(-1.5F, -2.0F, -1.5F, 3, 2, 3);
        body.setRotationPoint(0.0F, 23.0F, 0.0F);

        rightEye = new ModelRenderer(this, 24, 6);
        rightEye.addBox(-1.5F, 0.0F, -1.5F, 1, 1, 1);
        rightEye.setRotationPoint(0.0F, 20.0F, 0.0F);

        leftEye = new ModelRenderer(this, 28, 6);
        leftEye.addBox(0.5F, 0.0F, -1.5F, 1, 1, 1);
        leftEye.setRotationPoint(0.0F, 20.0F, 0.0F);

        backFin = new ModelRenderer(this, -3, 0);
        backFin.addBox(-1.5F, 0.0F, 0.0F, 3, 0, 3);
        backFin.setRotationPoint(0.0F, 22.0F, 1.5F);

        rightFin = new ModelRenderer(this, 25, 0);
        rightFin.addBox(-1.0F, 0.0F, 0.0F, 1, 0, 2);
        rightFin.setRotationPoint(-1.5F, 22.0F, -1.5F);

        leftFin = new ModelRenderer(this, 25, 0);
        leftFin.addBox(0.0F, 0.0F, 0.0F, 1, 0, 2);
        leftFin.setRotationPoint(1.5F, 22.0F, -1.5F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        body.render(scale);
        rightEye.render(scale);
        leftEye.render(scale);
        backFin.render(scale);
        rightFin.render(scale);
        leftFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale, Entity entity) {
        float wave = 0.4F * (float) Math.sin(ageInTicks * 0.2F);
        rightFin.rotateAngleZ = -0.2F + wave;
        leftFin.rotateAngleZ = 0.2F - wave;
    }
}
