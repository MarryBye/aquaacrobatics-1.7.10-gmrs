package com.marrybye.aquaacrobatics.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;
import com.marrybye.aquaacrobatics.config.ConfigHandler;

@Mixin(BlockFarmland.class)
public class BlockFarmlandMixin {

    @Redirect(
        method = "func_149821_m",
        require = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
    private Block aqua$hydrateFromFluidlog(World world, int x, int y, int z) {
        if (ConfigHandler.fluidlogConfig != null && ConfigHandler.fluidlogConfig.farmlandHydration
            && FluidlogManager.isWaterlogged(world, x, y, z)) return Blocks.water;
        return world.getBlock(x, y, z);
    }
}
