package com.marrybye.aquaacrobatics.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Cod model from the modern fish geometry (32x32 texture). */
public class ModelCod extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer nose;
    private final ModelRenderer rightFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer tailFin;
    private final ModelRenderer topFin;

    public ModelCod() {
        textureWidth = 32;
        textureHeight = 32;

        body = new ModelRenderer(this, 0, 0);
        body.addBox(-1.0F, -2.0F, 0.0F, 2, 4, 7);
        body.setRotationPoint(0.0F, 22.0F, 0.0F);

        head = new ModelRenderer(this, 11, 0);
        head.addBox(-1.0F, -2.0F, -3.0F, 2, 4, 3);
        head.setRotationPoint(0.0F, 22.0F, 0.0F);

        nose = new ModelRenderer(this, 0, 0);
        nose.addBox(-1.0F, -2.0F, -1.0F, 2, 3, 1);
        nose.setRotationPoint(0.0F, 22.0F, -3.0F);

        rightFin = new ModelRenderer(this, 22, 1);
        rightFin.addBox(-2.0F, 0.0F, -1.0F, 2, 0, 2);
        rightFin.setRotationPoint(-1.0F, 23.0F, 0.0F);
        rightFin.rotateAngleZ = -0.7853982F;

        leftFin = new ModelRenderer(this, 22, 4);
        leftFin.addBox(0.0F, 0.0F, -1.0F, 2, 0, 2);
        leftFin.setRotationPoint(1.0F, 23.0F, 0.0F);
        leftFin.rotateAngleZ = 0.7853982F;

        tailFin = new ModelRenderer(this, 22, 3);
        tailFin.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
        tailFin.setRotationPoint(0.0F, 22.0F, 7.0F);

        topFin = new ModelRenderer(this, 20, -6);
        topFin.addBox(0.0F, -1.0F, -1.0F, 0, 1, 6);
        topFin.setRotationPoint(0.0F, 20.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        body.render(scale);
        head.render(scale);
        nose.render(scale);
        rightFin.render(scale);
        leftFin.render(scale);
        tailFin.render(scale);
        topFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale, Entity entity) {
        float amplitude = entity != null && entity.isInWater() ? 1.0F : 1.5F;
        tailFin.rotateAngleY = -amplitude * 0.45F * (float) Math.sin(0.6F * ageInTicks);
    }
}
