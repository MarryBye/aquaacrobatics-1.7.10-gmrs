package com.marrybye.aquaacrobatics.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Conduit parts from the modern block entity renderer. */
public class ModelConduit extends ModelBase {

    private final ModelRenderer shell;
    private final ModelRenderer cage;
    private final ModelRenderer wind;
    private final ModelRenderer eye;

    public ModelConduit() {
        shell = new ModelRenderer(this);
        shell.textureWidth = 32;
        shell.textureHeight = 16;
        shell.addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6);

        cage = new ModelRenderer(this);
        cage.textureWidth = 32;
        cage.textureHeight = 16;
        cage.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);

        wind = new ModelRenderer(this);
        wind.textureWidth = 64;
        wind.textureHeight = 32;
        wind.addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16);

        eye = new ModelRenderer(this);
        eye.textureWidth = 16;
        eye.textureHeight = 16;
        eye.addBox(-4.0F, -4.0F, 0.0F, 8, 8, 0);
    }

    public void renderShell(float scale) {
        shell.render(scale);
    }

    public void renderCage(float scale) {
        cage.render(scale);
    }

    public void renderWind(float scale) {
        wind.render(scale);
    }

    public void renderEye(float scale) {
        eye.render(scale);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        renderShell(scale);
    }
}
