package com.marrybye.aquaacrobatics.client.render;

import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;

import com.marrybye.aquaacrobatics.common.fluid.FluidlogData;
import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;
import com.marrybye.aquaacrobatics.config.ConfigHandler;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Draws the water contained in waterlogged blocks that are not water-material blocks themselves.
 *
 * <p>
 * Water plants, sea pickles and bubble columns are drawn as part of the translucent chunk mesh. Solid blocks (slabs,
 * fences, chests, ...) cannot be moved to the translucent pass without losing their depth writes, so their water is
 * drawn here. Faces are culled against adjacent water cells, which means a fully submerged block does not add any
 * geometry and cannot create the old "water layer above water" artefact.
 */
@SideOnly(Side.CLIENT)
public class FluidlogRenderer {

    private static final double MAX_DISTANCE_SQ = 64.0D * 64.0D;

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (ConfigHandler.fluidlogConfig == null || !ConfigHandler.fluidlogConfig.renderWater) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        World world = minecraft.theWorld;
        EntityLivingBase view = minecraft.renderViewEntity;
        if (world == null || view == null) return;

        Set<Long> positions = FluidlogManager.getPositions(world);
        if (positions.isEmpty()) return;

        double viewX = view.lastTickPosX + (view.posX - view.lastTickPosX) * event.partialTicks;
        double viewY = view.lastTickPosY + (view.posY - view.lastTickPosY) * event.partialTicks;
        double viewZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * event.partialTicks;

        IIcon icon = Blocks.water.getIcon(1, 0);
        Tessellator tessellator = Tessellator.instance;

        boolean culling = GL11.glIsEnabled(GL11.GL_CULL_FACE);

        GL11.glPushMatrix();
        GL11.glTranslated(-viewX, -viewY, -viewZ);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_FOG);
        minecraft.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
        minecraft.entityRenderer.enableLightmap(event.partialTicks);

        tessellator.startDrawingQuads();
        for (Long key : positions) {
            int x = FluidlogData.x(key);
            int y = FluidlogData.y(key);
            int z = FluidlogData.z(key);

            double dx = x + 0.5D - viewX;
            double dy = y + 0.5D - viewY;
            double dz = z + 0.5D - viewZ;
            if (dx * dx + dy * dy + dz * dz > MAX_DISTANCE_SQ) continue;

            Block block = world.getBlock(x, y, z);
            if (block.getMaterial() == Material.air || block.getMaterial() == Material.water) continue;
            if (!FluidlogManager.isWaterlogged(world, x, y, z)) continue;

            WaterCellRenderer.render(tessellator, world, x, y, z, icon);
        }
        tessellator.draw();

        minecraft.entityRenderer.disableLightmap(event.partialTicks);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        if (culling) GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }
}
