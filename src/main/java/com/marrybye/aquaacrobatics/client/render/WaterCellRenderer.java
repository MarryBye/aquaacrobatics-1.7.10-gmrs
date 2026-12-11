package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

import com.marrybye.aquaacrobatics.common.block.IWaterCellBlock;
import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Emits the water volume for a single block cell.
 *
 * <p>
 * 1.13+ treats plants such as kelp and sea grass as water-filled cells. 1.7.10 renders those blocks as plain crosses,
 * so the water around them has to be added explicitly. The same code draws the water contained in waterlogged blocks
 * that is not a liquid block in the world.
 *
 * <p>
 * All faces are culled against neighbouring water cells and opaque cubes, and the surface height follows the vanilla
 * liquid height rules. Faces are inset by a thousandth of a block, exactly like vanilla, so the solid part of a
 * waterlogged slab does not z-fight with the water surface. No face is drawn against ice, matching Java Edition where
 * ice is a full wall and the water never covers it.
 */
@SideOnly(Side.CLIENT)
public final class WaterCellRenderer {

    /** Surface offset used by vanilla to keep faces above the block below them. */
    private static final double FACE_EPSILON = 0.001D;
    /** One source-water corner in the vanilla liquid height formula. */
    private static final float SOURCE_WEIGHT = 11.0F / 9.0F;

    private WaterCellRenderer() {}

    /**
     * Returns whether the cell holds water. Liquid blocks, water plants, bubble columns and fluid-logged blocks all
     * count.
     */
    public static boolean isWaterCell(IBlockAccess access, int x, int y, int z) {
        if (access == null) return false;
        Block block = access.getBlock(x, y, z);
        if (block.getMaterial() == Material.water) return true;
        if (block.getMaterial() == Material.air) return false;
        return FluidlogManager.getWaterLevel(access, x, y, z) >= 0;
    }

    /**
     * Liquid metadata of the cell. Water plants and bubble columns are full source cells.
     */
    public static int getWaterLevel(IBlockAccess access, int x, int y, int z) {
        if (access == null) return -1;
        Block block = access.getBlock(x, y, z);
        if (block.getMaterial() == Material.water) {
            return block instanceof BlockLiquid ? access.getBlockMetadata(x, y, z) : 0;
        }
        return FluidlogManager.getWaterLevel(access, x, y, z);
    }

    /**
     * Mirrors {@code RenderBlocks.getLiquidHeight} but reads the stored fluid log level instead of the unrelated
     * metadata of a fence, slab or plant.
     */
    public static float getWaterHeight(IBlockAccess access, int x, int y, int z) {
        int weight = 0;
        float height = 0.0F;

        for (int corner = 0; corner < 4; corner++) {
            int cx = x - (corner & 1);
            int cz = z - (corner >> 1 & 1);

            if (getWaterLevel(access, cx, y + 1, cz) >= 0) return 1.0F;

            int level = getWaterLevel(access, cx, y, cz);
            if (level >= 0) {
                if (level >= 8 || level == 0) {
                    height += SOURCE_WEIGHT;
                    weight += 11;
                } else {
                    height += BlockLiquid.getLiquidHeightPercent(level) * 10.0F;
                    weight += 10;
                }
                height += BlockLiquid.getLiquidHeightPercent(level);
                weight++;
            } else {
                Block block = access.getBlock(cx, y, cz);
                if (!block.getMaterial()
                    .isSolid()) {
                    height += 1.0F;
                    weight++;
                }
            }
        }

        return weight == 0 ? 1.0F : 1.0F - height / (float) weight;
    }

    /**
     * Only chunk compilation should receive the extra water geometry. Item rendering and the block highlight pass use
     * the same RenderBlocks class with a world or no access at all.
     */
    public static boolean isChunkRender(IBlockAccess access) {
        if (access == null) return false;
        if (access instanceof net.minecraft.world.ChunkCache) return true;
        return access.getClass()
            .getName()
            .contains("WorldSlice");
    }

    /**
     * Whether this block should get an additional water volume in the chunk mesh. Liquid blocks are rendered by
     * vanilla; the other water blocks only render in the translucent pass.
     */
    public static boolean shouldRenderWaterCell(Block block, IBlockAccess access) {
        return block instanceof IWaterCellBlock && block.getRenderBlockPass() == 1 && isChunkRender(access);
    }

    /**
     * Renders the water cell at the given position into the currently active tessellator.
     *
     * @return true if at least one face was emitted
     */
    public static boolean render(Tessellator tessellator, IBlockAccess access, int x, int y, int z) {
        return render(tessellator, access, x, y, z, Blocks.water.getIcon(1, 0));
    }

    public static boolean render(Tessellator tessellator, IBlockAccess access, int x, int y, int z, IIcon stillIcon) {
        if (stillIcon == null) return false;

        int selfLevel = getWaterLevel(access, x, y, z);
        if (selfLevel < 0) return false;

        Block self = access.getBlock(x, y, z);
        if (!(self instanceof BlockLiquid) && !hasRealWaterNeighbour(access, x, y, z)) return false;

        // Same corner order as RenderBlocks.renderBlockLiquid.
        double height00 = getWaterHeight(access, x, y, z) - FACE_EPSILON;
        double height01 = getWaterHeight(access, x, y, z + 1) - FACE_EPSILON;
        double height11 = getWaterHeight(access, x + 1, y, z + 1) - FACE_EPSILON;
        double height10 = getWaterHeight(access, x + 1, y, z) - FACE_EPSILON;
        if (Math.max(Math.max(height00, height01), Math.max(height11, height10)) <= FACE_EPSILON) return false;

        int color = Blocks.water.colorMultiplier(access, x, y, z);
        float red = ((color >> 16) & 255) / 255.0F;
        float green = ((color >> 8) & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
        boolean fluidlogged = access.getBlock(x, y, z)
            .getMaterial() != Material.water;
        // A cell completely surrounded by water or opaque blocks contributes no geometry. Checking this before
        // computing the four liquid heights avoids most of the work for dense kelp/seagrass fields.
        if (!hasExposedFace(access, x, y, z)) return false;

        IIcon flowIcon = Blocks.water.getIcon(2, selfLevel);
        double flowAngle = FluidlogManager.getFlowAngle(access, x, y, z);

        double x0 = x;
        double x1 = x + 1.0D;
        double z0 = z;
        double z1 = z + 1.0D;
        double yTop0 = y + height00;
        double yTop1 = y + height01;
        double yTop2 = y + height11;
        double yTop3 = y + height10;
        double yBottom = y + FACE_EPSILON;

        boolean rendered = false;

        if (shouldRenderFace(access, x, y + 1, z)) {
            tessellator.setNormal(0.0F, 1.0F, 0.0F);
            brightness(tessellator, access, x, y, z);
            color(tessellator, red, green, blue, 1.0F);

            IIcon topIcon = stillIcon;
            double u0 = stillIcon.getMinU();
            double v0 = stillIcon.getMinV();
            double u1 = stillIcon.getMinU();
            double v1 = stillIcon.getMaxV();
            double u2 = stillIcon.getMaxU();
            double v2 = stillIcon.getMaxV();
            double u3 = stillIcon.getMaxU();
            double v3 = stillIcon.getMinV();

            if (flowAngle > -999.0D && flowIcon != null) {
                topIcon = flowIcon;
                float sin = MathHelper.sin((float) flowAngle) * 0.25F;
                float cos = MathHelper.cos((float) flowAngle) * 0.25F;
                u0 = topIcon.getInterpolatedU(8.0F + (-cos - sin) * 16.0F);
                v0 = topIcon.getInterpolatedV(8.0F + (-cos + sin) * 16.0F);
                u1 = topIcon.getInterpolatedU(8.0F + (-cos + sin) * 16.0F);
                v1 = topIcon.getInterpolatedV(8.0F + (cos + sin) * 16.0F);
                u2 = topIcon.getInterpolatedU(8.0F + (cos + sin) * 16.0F);
                v2 = topIcon.getInterpolatedV(8.0F + (cos - sin) * 16.0F);
                u3 = topIcon.getInterpolatedU(8.0F + (cos - sin) * 16.0F);
                v3 = topIcon.getInterpolatedV(8.0F + (-cos - sin) * 16.0F);
            }

            tessellator.addVertexWithUV(x0, yTop0, z0, u0, v0);
            tessellator.addVertexWithUV(x0, yTop1, z1, u1, v1);
            tessellator.addVertexWithUV(x1, yTop2, z1, u2, v2);
            tessellator.addVertexWithUV(x1, yTop3, z0, u3, v3);
            // Vanilla draws the liquid surface with both windings so it is also visible from below the surface.
            tessellator.addVertexWithUV(x1, yTop3, z0, u3, v3);
            tessellator.addVertexWithUV(x1, yTop2, z1, u2, v2);
            tessellator.addVertexWithUV(x0, yTop1, z1, u1, v1);
            tessellator.addVertexWithUV(x0, yTop0, z0, u0, v0);
            rendered = true;
        }

        if (shouldRenderFace(access, x, y - 1, z)) {
            tessellator.setNormal(0.0F, -1.0F, 0.0F);
            brightness(tessellator, access, x, y - 1, z);
            color(tessellator, red, green, blue, 0.5F);
            double minU = stillIcon.getMinU();
            double maxU = stillIcon.getMaxU();
            double minV = stillIcon.getMinV();
            double maxV = stillIcon.getMaxV();
            tessellator.addVertexWithUV(x0, yBottom, z0, minU, minV);
            tessellator.addVertexWithUV(x1, yBottom, z0, maxU, minV);
            tessellator.addVertexWithUV(x1, yBottom, z1, maxU, maxV);
            tessellator.addVertexWithUV(x0, yBottom, z1, minU, maxV);
            rendered = true;
        }

        if (shouldRenderFace(access, x, y, z - 1)) {
            tessellator.setNormal(0.0F, 0.0F, -1.0F);
            brightness(tessellator, access, x, y, z - 1);
            color(tessellator, red, green, blue, 0.8F);
            addSide(tessellator, flowIcon, stillIcon, x0, yTop0, z0, x1, yTop3, z0, yBottom);
            rendered = true;
        }

        if (shouldRenderFace(access, x, y, z + 1)) {
            tessellator.setNormal(0.0F, 0.0F, 1.0F);
            brightness(tessellator, access, x, y, z + 1);
            color(tessellator, red, green, blue, 0.8F);
            addSide(tessellator, flowIcon, stillIcon, x1, yTop2, z1, x0, yTop1, z1, yBottom);
            rendered = true;
        }

        if (shouldRenderFace(access, x - 1, y, z)) {
            tessellator.setNormal(-1.0F, 0.0F, 0.0F);
            brightness(tessellator, access, x - 1, y, z);
            color(tessellator, red, green, blue, 0.6F);
            addSide(tessellator, flowIcon, stillIcon, x0, yTop1, z1, x0, yTop0, z0, yBottom);
            rendered = true;
        }

        if (shouldRenderFace(access, x + 1, y, z)) {
            tessellator.setNormal(1.0F, 0.0F, 0.0F);
            brightness(tessellator, access, x + 1, y, z);
            color(tessellator, red, green, blue, 0.6F);
            addSide(tessellator, flowIcon, stillIcon, x1, yTop3, z0, x1, yTop2, z1, yBottom);
            rendered = true;
        }

        return rendered;
    }

    /**
     * Adds one vertical water face. The four vertices are ordered bottom-left, top-left, top-right, bottom-right.
     */
    private static void addSide(Tessellator tessellator, IIcon flowIcon, IIcon stillIcon, double xLeft, double yTopLeft,
        double zLeft, double xRight, double yTopRight, double zRight, double yBottom) {
        IIcon icon = flowIcon == null ? stillIcon : flowIcon;
        double minU = icon.getMinU();
        double maxU = icon.getMaxU();
        double minV = icon.getMinV();
        double maxV = icon.getMaxV();
        tessellator.addVertexWithUV(xLeft, yBottom, zLeft, minU, maxV);
        tessellator.addVertexWithUV(xLeft, yTopLeft, zLeft, minU, minV);
        tessellator.addVertexWithUV(xRight, yTopRight, zRight, maxU, minV);
        tessellator.addVertexWithUV(xRight, yBottom, zRight, maxU, maxV);
    }

    /**
     * A waterlogged cell that is completely enclosed by water or opaque blocks is invisible and does not need its own
     * water box. Faces are culled exactly like vanilla liquid faces: only the boundary between water and a non-water
     * block is drawn.
     */
    private static boolean hasExposedFace(IBlockAccess access, int x, int y, int z) {
        return isExposed(access, x + 1, y, z) || isExposed(access, x - 1, y, z)
            || isExposed(access, x, y + 1, z)
            || isExposed(access, x, y - 1, z)
            || isExposed(access, x, y, z + 1)
            || isExposed(access, x, y, z - 1);
    }

    private static boolean isExposed(IBlockAccess access, int x, int y, int z) {
        if (isWaterCell(access, x, y, z)) return false;
        return !access.getBlock(x, y, z)
            .isOpaqueCube();
    }

    private static boolean shouldRenderFace(IBlockAccess access, int x, int y, int z) {
        Block neighbour = access.getBlock(x, y, z);
        if (neighbour.isOpaqueCube()) return false;
        // Java Edition keeps water and ice as separate volumes: no water face is drawn over ice or another
        // translucent full cube, otherwise the water plane hides the block and leaves a wall around it.
        Material material = neighbour.getMaterial();
        if (material == Material.ice || material == Material.packedIce) return false;
        if (isTranslucentCube(neighbour)) return false;
        return !isWaterCell(access, x, y, z);
    }

    private static boolean isTranslucentCube(Block block) {
        return !block.isOpaqueCube() && block.renderAsNormalBlock() && block.getRenderBlockPass() == 1;
    }

    private static boolean hasRealWaterNeighbour(IBlockAccess access, int x, int y, int z) {
        for (int side = 0; side < 6; side++) {
            int nx = x + (side == 0 ? -1 : side == 1 ? 1 : 0);
            int ny = y + (side == 2 ? -1 : side == 3 ? 1 : 0);
            int nz = z + (side == 4 ? -1 : side == 5 ? 1 : 0);
            Block block = access.getBlock(nx, ny, nz);
            if (block.getMaterial() == Material.water && !(block instanceof IWaterCellBlock)) return true;
            if (FluidlogManager.getWaterLevel(access, nx, ny, nz) >= 0) return true;
        }
        return false;
    }

    private static void brightness(Tessellator tessellator, IBlockAccess access, int x, int y, int z) {
        tessellator.setBrightness(Blocks.water.getMixedBrightnessForBlock(access, x, y, z));
    }

    private static void color(Tessellator tessellator, float red, float green, float blue, float shade) {
        tessellator.setColorOpaque_F(red * shade, green * shade, blue * shade);
    }
}
