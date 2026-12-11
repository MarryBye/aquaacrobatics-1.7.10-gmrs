package com.marrybye.aquaacrobatics.mixins.early.minecraft.client;

import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.aquaacrobatics.config.ConfigHandler;

/**
 * The mod ships the 1.13+ grey water textures for both vanilla and modded renderers. When the old colour option is
 * selected, multiply them by the colour of the old blue texture so the old look is preserved.
 */
@Mixin(BlockLiquid.class)
public abstract class BlockLiquidClientMixin {

    /** Old water_still colour divided by the grey channel value of the new texture. */
    private static final int LEGACY_RED = 0x3B;
    private static final int LEGACY_GREEN = 0x77;
    private static final int LEGACY_BLUE = 0xFF;

    @Inject(method = "colorMultiplier", at = @At("RETURN"), cancellable = true)
    private void aqua$legacyWaterTint(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        if (ConfigHandler.BlocksConfig.newWaterColors) return;
        if (((BlockLiquid) (Object) this).getMaterial() != Material.water) return;

        int color = cir.getReturnValue();
        int red = (((color >> 16) & 255) * LEGACY_RED) / 255;
        int green = (((color >> 8) & 255) * LEGACY_GREEN) / 255;
        int blue = ((color & 255) * LEGACY_BLUE) / 255;
        cir.setReturnValue((red << 16) | (green << 8) | blue);
    }
}
