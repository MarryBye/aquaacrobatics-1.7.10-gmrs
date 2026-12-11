package com.marrybye.aquaacrobatics.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Salmon model from the modern fish geometry (32x32 texture). */
public class ModelSalmon extends ModelBase {

    private final ModelRenderer bodyFront;
    private final ModelRenderer bodyBack;
    private final ModelRenderer head;
    private final ModelRenderer backFin;
    private final ModelRenderer topFrontFin;
    private final ModelRenderer topBackFin;
    private final ModelRenderer rightFin;
    private final ModelRenderer leftFin;

    public ModelSalmon() {
        textureWidth = 32;
        textureHeight = 32;

        bodyFront = new ModelRenderer(this, 0, 0);
        bodyFront.addBox(-1.5F, -2.5F, 0.0F, 3, 5, 8);
        bodyFront.setRotationPoint(0.0F, 20.0F, -7.2F);

        bodyBack = new ModelRenderer(this, 0, 13);
        bodyBack.addBox(-1.5F, -2.5F, 0.0F, 3, 5, 8);
        bodyBack.setRotationPoint(0.0F, 20.0F, 0.8F);

        head = new ModelRenderer(this, 22, 0);
        head.addBox(-1.0F, -2.0F, -3.0F, 2, 4, 3);
        head.setRotationPoint(0.0F, 20.0F, -7.2F);

        backFin = new ModelRenderer(this, 20, 10);
        backFin.addBox(0.0F, -2.5F, 0.0F, 0, 5, 6);
        backFin.setRotationPoint(0.0F, 0.0F, 8.0F);
        bodyBack.addChild(backFin);

        topFrontFin = new ModelRenderer(this, 2, 1);
        topFrontFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        topFrontFin.setRotationPoint(0.0F, -4.5F, 5.0F);
        bodyFront.addChild(topFrontFin);

        topBackFin = new ModelRenderer(this, 0, 2);
        topBackFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 4);
        topBackFin.setRotationPoint(0.0F, -4.5F, -1.0F);
        bodyBack.addChild(topBackFin);

        rightFin = new ModelRenderer(this, -4, 0);
        rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        rightFin.setRotationPoint(-1.5F, 21.5F, -7.2F);
        rightFin.rotateAngleZ = -0.7853982F;

        leftFin = new ModelRenderer(this, 0, 0);
        leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        leftFin.setRotationPoint(1.5F, 21.5F, -7.2F);
        leftFin.rotateAngleZ = 0.7853982F;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        bodyFront.render(scale);
        bodyBack.render(scale);
        head.render(scale);
        rightFin.render(scale);
        leftFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale, Entity entity) {
        float amplitude = 1.0F;
        float angle = 1.0F;
        if (entity != null && !entity.isInWater()) {
            amplitude = 1.3F;
            angle = 1.7F;
        }
        bodyBack.rotateAngleY = -amplitude * 0.25F * (float) Math.sin(angle * 0.6F * ageInTicks);
    }
}
