package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import com.marrybye.aquaacrobatics.common.block.AquaRenderTypes;
import com.marrybye.aquaacrobatics.common.block.BlockSeaPickle;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;

/**
 * Renders the modern sea pickle block model: one to four small pickles with the exact 16x16 texture UVs from the
 * vanilla block model. The previous renderer drew four full-texture crossed quads, which is why the block looked like
 * its texture sheet in the world and in the inventory.
 */
public class RenderSeaPickle implements ISimpleBlockRenderingHandler {

    private static final int[][] POSITIONS = { { 8, 8, 6 }, { 0, 0, 0 }, { 0, 0, 0 }, { 0, 0, 0 } };
    private static final int[][] COUNT_TWO = { { 5, 5, 6 }, { 10, 10, 4 } };
    private static final int[][] COUNT_THREE = { { 8, 11, 6 }, { 4, 4, 4 }, { 10, 6, 6 } };
    private static final int[][] COUNT_FOUR = { { 4, 4, 6 }, { 11, 12, 4 }, { 11, 4, 6 }, { 4, 10, 7 } };

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        IIcon icon = block.getIcon(0, metadata);
        if (icon == null) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        renderPickle(tessellator, 0, 0, 0, 8, 8, 6, icon);
        tessellator.draw();
        GL11.glPopMatrix();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        int meta = world.getBlockMetadata(x, y, z);
        int count = BlockSeaPickle.count(meta);
        IIcon icon = block.getIcon(0, meta);
        if (icon == null) return true;
        Tessellator tessellator = Tessellator.instance;
        // Never open or close the tessellator here: the chunk builder owns it.
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        int[][] positions = positions(count);
        for (int i = 0; i < count; i++) {
            int[] p = positions[i];
            renderPickle(tessellator, x, y, z, p[0], p[1], p[2], icon);
        }
        return true;
    }

    private static int[][] positions(int count) {
        if (count <= 1) return POSITIONS;
        if (count == 2) return COUNT_TWO;
        if (count == 3) return COUNT_THREE;
        return COUNT_FOUR;
    }

    private static void renderPickle(Tessellator tessellator, double bx, double by, double bz, int centreX, int centreZ,
        int height, IIcon icon) {
        double x0 = bx + (centreX - 2) / 16.0D;
        double x1 = bx + (centreX + 2) / 16.0D;
        double z0 = bz + (centreZ - 2) / 16.0D;
        double z1 = bz + (centreZ + 2) / 16.0D;
        double y0 = by;
        double y1 = by + height / 16.0D;

        quad(tessellator, icon, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, 8, 1, 12, 5, 0, -1, 0);
        quad(tessellator, icon, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, 4, 1, 8, 5, 0, 1, 0);
        // The modern model has a second, slightly inset top face with the "hole" part of the texture.
        double capY = y1 - 0.05D / 16.0D;
        quad(tessellator, icon, x0, capY, z1, x1, capY, z1, x1, capY, z0, x0, capY, z0, 8, 1, 12, 5, 0, 1, 0);

        quad(tessellator, icon, x0, y1, z0, x0, y0, z0, x1, y0, z0, x1, y1, z0, 4, 5, 8, 5 + height, 0, 0, -1);
        quad(tessellator, icon, x1, y1, z1, x1, y0, z1, x0, y0, z1, x0, y1, z1, 0, 5, 4, 5 + height, 0, 0, 1);
        quad(tessellator, icon, x0, y1, z1, x0, y0, z1, x0, y0, z0, x0, y1, z0, 8, 5, 12, 5 + height, -1, 0, 0);
        quad(tessellator, icon, x1, y1, z0, x1, y0, z0, x1, y0, z1, x1, y1, z1, 12, 5, 16, 5 + height, 1, 0, 0);

        // The little branching tips on top.
        double finY0 = by + (height - 0.8D) / 16.0D;
        double finY1 = by + (height + 2.7D) / 16.0D;
        double half = 0.5D / 16.0D;
        double cx = bx + centreX / 16.0D;
        double cz = bz + centreZ / 16.0D;
        quad(
            tessellator,
            icon,
            cx - half,
            finY1,
            cz,
            cx - half,
            finY0,
            cz,
            cx + half,
            finY0,
            cz,
            cx + half,
            finY1,
            cz,
            1,
            0,
            3,
            5,
            0,
            0,
            -1);
        quad(
            tessellator,
            icon,
            cx + half,
            finY1,
            cz,
            cx + half,
            finY0,
            cz,
            cx - half,
            finY0,
            cz,
            cx - half,
            finY1,
            cz,
            3,
            0,
            1,
            5,
            0,
            0,
            1);
        quad(
            tessellator,
            icon,
            cx,
            finY1,
            cz + half,
            cx,
            finY0,
            cz + half,
            cx,
            finY0,
            cz - half,
            cx,
            finY1,
            cz - half,
            13,
            0,
            15,
            5,
            -1,
            0,
            0);
        quad(
            tessellator,
            icon,
            cx,
            finY1,
            cz - half,
            cx,
            finY0,
            cz - half,
            cx,
            finY0,
            cz + half,
            cx,
            finY1,
            cz + half,
            15,
            0,
            13,
            5,
            1,
            0,
            0);
    }

    private static void quad(Tessellator tessellator, IIcon icon, double x0, double y0, double z0, double x1, double y1,
        double z1, double x2, double y2, double z2, double x3, double y3, double z3, double u0, double v0, double u1,
        double v1, float nx, float ny, float nz) {
        // Draw both windings. The pickle boxes are tiny and the block sits in the translucent pass, where a wrong
        // winding would silently hide a face; double siding is cheaper than a second special-case renderer.
        tessellator.setNormal(nx, ny, nz);
        tessellator.addVertexWithUV(x0, y0, z0, icon.getInterpolatedU(u0), icon.getInterpolatedV(v0));
        tessellator.addVertexWithUV(x1, y1, z1, icon.getInterpolatedU(u1), icon.getInterpolatedV(v0));
        tessellator.addVertexWithUV(x2, y2, z2, icon.getInterpolatedU(u1), icon.getInterpolatedV(v1));
        tessellator.addVertexWithUV(x3, y3, z3, icon.getInterpolatedU(u0), icon.getInterpolatedV(v1));

        tessellator.setNormal(-nx, -ny, -nz);
        tessellator.addVertexWithUV(x3, y3, z3, icon.getInterpolatedU(u0), icon.getInterpolatedV(v1));
        tessellator.addVertexWithUV(x2, y2, z2, icon.getInterpolatedU(u1), icon.getInterpolatedV(v1));
        tessellator.addVertexWithUV(x1, y1, z1, icon.getInterpolatedU(u1), icon.getInterpolatedV(v0));
        tessellator.addVertexWithUV(x0, y0, z0, icon.getInterpolatedU(u0), icon.getInterpolatedV(v0));
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return AquaRenderTypes.seaPickle;
    }
}
