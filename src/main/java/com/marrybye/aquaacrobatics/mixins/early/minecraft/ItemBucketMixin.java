package com.marrybye.aquaacrobatics.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;
import com.marrybye.aquaacrobatics.mixins.early.minecraft.accessor.ItemInvoker;

/**
 * Water buckets fill the clicked waterloggable block itself, and an empty bucket picks the water back up. This mirrors
 * the Java Edition bucket rules: the bucket never places a water block on the neighbouring face of a waterloggable
 * block.
 */
@Mixin(ItemBucket.class)
public abstract class ItemBucketMixin {

    @Shadow
    private Block isFull;

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void aqua$bucketOnWaterloggable(ItemStack stack, World world, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (!FluidlogManager.enabled()) return;

        boolean filling = this.isFull != null && this.isFull.getMaterial() == Material.water;
        boolean emptying = this.isFull == Blocks.air;
        if (!filling && !emptying) return;

        MovingObjectPosition hit;
        try {
            hit = ((ItemInvoker) this).aqua$getMovingObjectPosition(world, player, false);
        } catch (Throwable ignored) {
            // Fallback for the unlikely case where the invoker interface was not applied.
            hit = player.rayTrace(5.0D, 1.0F);
        }
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;

        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;
        Block block = world.getBlock(x, y, z);
        if (block.getMaterial() == Material.water || !FluidlogManager.isFluidloggable(block)) return;

        if (filling) {
            int level = FluidlogManager.getWaterLevel(world, x, y, z);
            // A source stays a source, exactly like pouring a bucket onto a source water block.
            if (level == 0) {
                cir.setReturnValue(stack);
                return;
            }

            if (!player.canPlayerEdit(x, y, z, hit.sideHit, stack)) return;

            // Flowing water inside a waterloggable block is topped up to a source, so a bucket can finish a cell that
            // only received a thin layer of flow.
            if (!world.isRemote) {
                FluidlogManager.setWaterLevel(world, x, y, z, 0);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "liquid.water", 1.0F, 1.0F);
            }

            if (player.capabilities.isCreativeMode) {
                cir.setReturnValue(stack);
                return;
            }

            if (--stack.stackSize <= 0) {
                cir.setReturnValue(new ItemStack(Items.bucket));
            } else {
                if (!player.inventory.addItemStackToInventory(new ItemStack(Items.bucket))) {
                    player.dropPlayerItemWithRandomChoice(new ItemStack(Items.bucket), false);
                }
                cir.setReturnValue(stack);
            }
            return;
        }

        if (!FluidlogManager.isWaterlogged(world, x, y, z)) {
            cir.setReturnValue(stack);
            return;
        }

        if (!player.canPlayerEdit(x, y, z, hit.sideHit, stack)) return;

        if (!world.isRemote) {
            FluidlogManager.setWaterLevel(world, x, y, z, -1);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "liquid.water", 1.0F, 1.0F);
        }

        if (player.capabilities.isCreativeMode) {
            cir.setReturnValue(stack);
            return;
        }

        if (--stack.stackSize <= 0) {
            cir.setReturnValue(new ItemStack(Items.water_bucket));
        } else {
            if (!player.inventory.addItemStackToInventory(new ItemStack(Items.water_bucket))) {
                player.dropPlayerItemWithRandomChoice(new ItemStack(Items.water_bucket), false);
            }
            cir.setReturnValue(stack);
        }
    }
}
