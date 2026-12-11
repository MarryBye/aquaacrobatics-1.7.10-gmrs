package com.marrybye.aquaacrobatics.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Modern trident geometry (32x32 texture). */
public class ModelTrident extends ModelBase {

    private final ModelRenderer pole;

    public ModelTrident() {
        textureWidth = 32;
        textureHeight = 32;

        pole = new ModelRenderer(this, 0, 6);
        pole.addBox(-0.5F, 2.0F, -0.5F, 1, 25, 1);
        pole.setRotationPoint(0.0F, 0.0F, 0.0F);

        ModelRenderer base = new ModelRenderer(this, 4, 0);
        base.addBox(-1.5F, 0.0F, -0.5F, 3, 2, 1);
        pole.addChild(base);

        ModelRenderer leftSpike = new ModelRenderer(this, 4, 3);
        leftSpike.addBox(-2.5F, -3.0F, -0.5F, 1, 4, 1);
        pole.addChild(leftSpike);

        ModelRenderer middleSpike = new ModelRenderer(this, 0, 0);
        middleSpike.addBox(-0.5F, -4.0F, -0.5F, 1, 4, 1);
        pole.addChild(middleSpike);

        ModelRenderer rightSpike = new ModelRenderer(this, 4, 3);
        rightSpike.mirror = true;
        rightSpike.addBox(1.5F, -3.0F, -0.5F, 1, 4, 1);
        pole.addChild(rightSpike);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        pole.render(scale);
    }
}
