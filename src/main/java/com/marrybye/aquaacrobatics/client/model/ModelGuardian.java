package com.marrybye.aquaacrobatics.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/**
 * Guardian model rebuilt from the modern geometry. The old placeholder was a single cube over the 64x64 guardian
 * texture, so every UV was wrong. This version recreates the head, twelve spikes, the eye and the segmented tail.
 */
public class ModelGuardian extends ModelBase {

    private static final float[] SPIKE_X_ROT = { 1.75F, 0.25F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, 1.25F, 0.75F, 0.0F,
        0.0F };
    private static final float[] SPIKE_Y_ROT = { 0.0F, 0.0F, 0.0F, 0.0F, 0.25F, 1.75F, 1.25F, 0.75F, 0.0F, 0.0F, 0.0F,
        0.0F };
    private static final float[] SPIKE_Z_ROT = { 0.0F, 0.0F, 0.25F, 1.75F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.75F,
        1.25F };
    private static final float[] SPIKE_X = { 0.0F, 0.0F, 8.0F, -8.0F, -8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F, 8.0F,
        -8.0F };
    private static final float[] SPIKE_Y = { -8.0F, -8.0F, -8.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F,
        8.0F };
    private static final float[] SPIKE_Z = { 8.0F, -8.0F, 0.0F, 0.0F, -8.0F, -8.0F, 8.0F, 8.0F, 8.0F, -8.0F, 0.0F,
        0.0F };

    private final ModelRenderer head;
    private final ModelRenderer eye;
    private final ModelRenderer[] spikes = new ModelRenderer[12];
    private final ModelRenderer tail0;
    private final ModelRenderer tail1;
    private final ModelRenderer tail2;

    public ModelGuardian() {
        textureWidth = 64;
        textureHeight = 64;

        head = new ModelRenderer(this, 0, 0);
        head.addBox(-6.0F, 10.0F, -8.0F, 12, 12, 16);
        head.setTextureOffset(0, 28);
        head.addBox(-8.0F, 10.0F, -6.0F, 2, 12, 12);
        head.setTextureOffset(16, 40);
        head.addBox(-6.0F, 8.0F, -6.0F, 12, 2, 12);
        head.addBox(-6.0F, 22.0F, -6.0F, 12, 2, 12);
        head.setRotationPoint(0.0F, 0.0F, 0.0F);

        ModelRenderer rightSide = new ModelRenderer(this, 0, 28);
        rightSide.mirror = true;
        rightSide.addBox(6.0F, 10.0F, -6.0F, 2, 12, 12);
        head.addChild(rightSide);

        for (int i = 0; i < spikes.length; i++) {
            spikes[i] = new ModelRenderer(this, 0, 0);
            spikes[i].addBox(-1.0F, -4.5F, -1.0F, 2, 9, 2);
            spikes[i].setRotationPoint(SPIKE_X[i], 16.0F + SPIKE_Y[i], SPIKE_Z[i]);
            spikes[i].rotateAngleX = (float) Math.PI * SPIKE_X_ROT[i];
            spikes[i].rotateAngleY = (float) Math.PI * SPIKE_Y_ROT[i];
            spikes[i].rotateAngleZ = (float) Math.PI * SPIKE_Z_ROT[i];
            head.addChild(spikes[i]);
        }

        eye = new ModelRenderer(this, 8, 0);
        eye.addBox(-1.0F, 15.0F, 0.0F, 2, 2, 1);
        eye.setRotationPoint(0.0F, 0.0F, -8.25F);
        head.addChild(eye);

        tail0 = new ModelRenderer(this, 40, 0);
        tail0.addBox(-2.0F, 14.0F, 7.0F, 4, 4, 8);
        tail0.setRotationPoint(0.0F, 0.0F, 0.0F);
        head.addChild(tail0);

        tail1 = new ModelRenderer(this, 0, 54);
        tail1.addBox(0.0F, 14.0F, 0.0F, 3, 3, 7);
        tail1.setRotationPoint(-1.5F, 0.5F, 14.0F);
        tail0.addChild(tail1);

        tail2 = new ModelRenderer(this, 41, 32);
        tail2.addBox(0.0F, 14.0F, 0.0F, 2, 2, 6);
        tail2.setTextureOffset(25, 19);
        tail2.addBox(1.0F, 10.5F, 3.0F, 1, 9, 9);
        tail2.setRotationPoint(0.5F, 0.5F, 6.0F);
        tail1.addChild(tail2);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        head.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale, Entity entity) {
        head.rotateAngleY = netHeadYaw / 57.295776F;
        head.rotateAngleX = headPitch / 57.295776F;

        float swim = ageInTicks;
        tail0.rotateAngleY = (float) Math.sin(swim) * (float) Math.PI * 0.05F;
        tail1.rotateAngleY = (float) Math.sin(swim) * (float) Math.PI * 0.1F;
        tail2.rotateAngleY = (float) Math.sin(swim) * (float) Math.PI * 0.15F;

        for (int i = 0; i < spikes.length; i++) {
            float offset = 1.0F + (float) Math.cos(ageInTicks * 1.5F + i) * 0.01F;
            spikes[i].rotationPointX = SPIKE_X[i] * offset;
            spikes[i].rotationPointY = 16.0F + SPIKE_Y[i] * offset;
            spikes[i].rotationPointZ = SPIKE_Z[i] * offset;
        }

        eye.rotationPointX = 0.0F;
        eye.rotationPointY = 0.0F;
    }
}
