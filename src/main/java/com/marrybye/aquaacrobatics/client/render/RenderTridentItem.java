package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.marrybye.aquaacrobatics.client.model.ModelTrident;

public class RenderTridentItem implements IItemRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "aquaacrobatics:textures/entity/trident/trident.png");
    private final ModelTrident model = new ModelTrident();

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON
            || type == ItemRenderType.ENTITY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        if (type == ItemRenderType.ENTITY) {
            return helper == ItemRendererHelper.ENTITY_ROTATION || helper == ItemRendererHelper.ENTITY_BOBBING;
        }
        return helper == ItemRendererHelper.EQUIPPED_BLOCK;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TEXTURE);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            // Undo Forge's EQUIPPED_BLOCK offset and the ItemRenderer's 0.4F first-person scale, then use the same
            // hand basis as the modern ItemInHandLayer. This keeps the pole in the lower-right corner instead of
            // stretching across the screen.
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            GL11.glScalef(2.5F, 2.5F, 2.5F);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(0.8F, 0.8F, 0.8F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            model.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        } else if (type == ItemRenderType.EQUIPPED) {
            // Undo the isFull3D() weapon transform applied by RenderBiped, then apply the modern right-hand basis.
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(100.0F, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(1.6F, -1.6F, 1.6F);
            GL11.glTranslatef(0.0625F, -0.625F, 0.125F);
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(1.0F / 16.0F, 0.125F, -0.625F);
            GL11.glScalef(0.7F, 0.7F, 0.7F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            model.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        } else if (type == ItemRenderType.ENTITY) {
            GL11.glTranslatef(0.0F, 0.2F, 0.0F);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(0.5F, 0.0F, 0.5F);
            model.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        }
        GL11.glPopMatrix();
    }
}
