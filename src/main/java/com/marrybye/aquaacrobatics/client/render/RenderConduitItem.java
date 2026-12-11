package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.aquaacrobatics.client.model.ModelConduit;

public class RenderConduitItem implements IItemRenderer {

    private static final ResourceLocation CAGE = new ResourceLocation(
        "aquaacrobatics:textures/entity/conduit/cage.png");
    private final ModelConduit model = new ModelConduit();

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(CAGE);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glTranslatef(8.0F, 8.0F, 0.0F);
        GL11.glScalef(16.0F, -16.0F, 16.0F);
        GL11.glRotatef(-15.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(-25.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(5.0F, 0.0F, 0.0F, 1.0F);
        model.renderCage(0.0625F);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }
}
