package com.marrybye.aquaacrobatics.mixins.early.minecraft.client;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.aquaacrobatics.client.render.WaterCellRenderer;

@Mixin(RenderBlocks.class)
public abstract class RenderBlocksMixin {

    @Shadow
    public IBlockAccess blockAccess;

    /**
     * Water plants and bubble columns are no longer a missing block in the water volume. The water is emitted into
     * the translucent chunk mesh before the block itself, so lighting, depth and blending match normal water.
     */
    @Inject(method = "renderBlockByRenderType", at = @At("HEAD"))
    private void aqua$renderWaterCell(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!WaterCellRenderer.shouldRenderWaterCell(block, this.blockAccess)) return;
        WaterCellRenderer.render(Tessellator.instance, this.blockAccess, x, y, z);
    }

    /**
     * Vanilla reads liquid heights from the metadata of whatever block sits next to water. Kelp metadata is an age,
     * not a liquid level, so the water surface around it dips. Delegate water height to the shared water-cell rules
     * which keep liquid metadata for real liquids and use source height for plants and waterlogged blocks.
     */
    @Inject(method = "getLiquidHeight", at = @At("HEAD"), cancellable = true)
    private void aqua$getWaterHeight(int x, int y, int z, Material material, CallbackInfoReturnable<Float> cir) {
        if (material != Material.water || this.blockAccess == null) return;
        cir.setReturnValue(WaterCellRenderer.getWaterHeight(this.blockAccess, x, y, z));
    }
}
