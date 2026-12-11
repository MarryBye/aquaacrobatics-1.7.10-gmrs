package com.marrybye.aquaacrobatics.mixins.early.minecraft.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;

/**
 * The underwater fog colour, the fog density, the water overlay and the underwater FOV are all chosen from the block
 * at the camera viewpoint. A waterlogged cell is a fence or a sign, not a water block, so 1.7.10 sees dry land while
 * the camera is inside water. Report the cell as water when the viewpoint is below its surface.
 */
@Mixin(ActiveRenderInfo.class)
public class ActiveRenderInfoMixin {

    @Inject(method = "getBlockAtEntityViewpoint", at = @At("RETURN"), cancellable = true)
    private static void aqua$waterloggedViewpoint(World world, EntityLivingBase entity, float partialTicks,
        CallbackInfoReturnable<Block> cir) {
        Block result = cir.getReturnValue();
        if (result != null && result.getMaterial() == Material.water) return;

        Vec3 view = ActiveRenderInfo.projectViewFromEntity(entity, (double) partialTicks);
        int x = MathHelper.floor_double(view.xCoord);
        int y = MathHelper.floor_double(view.yCoord);
        int z = MathHelper.floor_double(view.zCoord);

        int level = FluidlogManager.getWaterLevel(world, x, y, z);
        if (level < 0) return;

        float surface = (float) (y + 1) - (BlockLiquid.getLiquidHeightPercent(level) - 0.11111111F);
        if (view.yCoord < (double) surface) cir.setReturnValue(Blocks.water);
    }
}
