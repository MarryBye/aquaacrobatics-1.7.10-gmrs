package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.aquaacrobatics.client.model.ModelConduit;
import com.marrybye.aquaacrobatics.common.block.TileEntityConduit;

public class RenderConduit extends TileEntitySpecialRenderer {

    private static final ResourceLocation SHELL = new ResourceLocation(
        "aquaacrobatics:textures/entity/conduit/base.png");
    private static final ResourceLocation CAGE = new ResourceLocation(
        "aquaacrobatics:textures/entity/conduit/cage.png");
    private static final ResourceLocation WIND = new ResourceLocation(
        "aquaacrobatics:textures/entity/conduit/wind.png");
    private static final ResourceLocation VERTICAL_WIND = new ResourceLocation(
        "aquaacrobatics:textures/entity/conduit/wind_vertical.png");
    private static final ResourceLocation OPEN_EYE = new ResourceLocation(
        "aquaacrobatics:textures/entity/conduit/open_eye.png");
    private static final ResourceLocation CLOSED_EYE = new ResourceLocation(
        "aquaacrobatics:textures/entity/conduit/closed_eye.png");

    private final ModelConduit model = new ModelConduit();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityConduit conduit = (TileEntityConduit) tile;
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        if (!conduit.active) {
            bindTexture(SHELL);
            GL11.glRotatef((conduit.ticks + partialTicks) * 1.5F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(0.9F, 0.9F, 0.9F);
            model.renderShell(0.0625F);
        } else {
            float rotation = (conduit.ticks + partialTicks) * 3.0F;
            bindTexture(CAGE);
            GL11.glRotatef(rotation, 0.408F, 0.816F, 0.408F);
            model.renderCage(0.0625F);

            bindTexture(conduit.animationPhase == 1 ? VERTICAL_WIND : WIND);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);
            GL11.glRotatef(rotation * 0.7F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(1.05F, 1.05F, 1.05F);
            model.renderWind(0.0625F);
            GL11.glDepthMask(true);
            GL11.glDisable(GL11.GL_BLEND);

            bindTexture(conduit.ticks % 80 < 60 ? OPEN_EYE : CLOSED_EYE);
            GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, -0.26F);
            GL11.glScalef(0.8F, 0.8F, 0.8F);
            model.renderEye(0.0625F);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
