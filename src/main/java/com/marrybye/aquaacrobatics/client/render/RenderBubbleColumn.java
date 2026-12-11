package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import com.marrybye.aquaacrobatics.common.block.AquaRenderTypes;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;

/**
 * Bubble columns are water cells. The water geometry is emitted by {@link WaterCellRenderer} for every
 * water-material block in the translucent pass, so this handler only has to keep the block in that pass and report
 * that it was rendered.
 */
public class RenderBubbleColumn implements ISimpleBlockRenderingHandler {

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        return true;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return AquaRenderTypes.bubbleColumn;
    }
}
