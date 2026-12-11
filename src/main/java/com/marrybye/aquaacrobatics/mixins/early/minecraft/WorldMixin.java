package com.marrybye.aquaacrobatics.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.aquaacrobatics.common.fluid.FluidlogManager;
import com.marrybye.aquaacrobatics.config.ConfigHandler;

@Mixin(World.class)
public class WorldMixin {

    @Unique
    private Block aqua$previousBlock;
    @Unique
    private int aqua$previousMeta;
    @Unique
    private boolean aqua$previousWaterlogged;
    @Unique
    private int aqua$previousWaterLevel;

    @Inject(method = "handleMaterialAcceleration", require = 0, at = @At("HEAD"), cancellable = true)
    private void aqua$waterloggedAcceleration(AxisAlignedBB box, Material material, Entity entity,
        CallbackInfoReturnable<Boolean> cir) {
        if (material == Material.water && FluidlogManager.isAnyWaterloggedInAABB((World) (Object) this, box)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "setBlock", require = 0, at = @At("HEAD"))
    private void aqua$captureBlockBeforeSet(int x, int y, int z, Block block, int meta, int flags,
        CallbackInfoReturnable<Boolean> cir) {
        World world = (World) (Object) this;
        Block previous = world.getBlock(x, y, z);
        this.aqua$previousBlock = previous;
        this.aqua$previousMeta = world.getBlockMetadata(x, y, z);
        if (!world.isRemote && FluidlogManager.isWaterlogged(world, x, y, z)
            && !FluidlogManager.isFluidloggable(previous)) {
            // Data left by an older save, or by a block that has already disappeared. Never let it waterlog a new
            // block that is placed in the same cell later.
            FluidlogManager.discardWaterlog(world, x, y, z);
            this.aqua$previousWaterlogged = false;
            this.aqua$previousWaterLevel = -1;
        } else {
            this.aqua$previousWaterlogged = FluidlogManager.isWaterlogged(world, x, y, z);
            this.aqua$previousWaterLevel = FluidlogManager.getWaterLevel(world, x, y, z);
        }
    }

    @Inject(method = "setBlock", require = 0, at = @At("RETURN"))
    private void aqua$afterSetBlock(int x, int y, int z, Block block, int meta, int flags,
        CallbackInfoReturnable<Boolean> cir) {
        Block previous = this.aqua$previousBlock;
        int previousMeta = this.aqua$previousMeta;
        boolean wasWaterlogged = this.aqua$previousWaterlogged;
        int previousWaterLevel = this.aqua$previousWaterLevel;
        this.aqua$previousBlock = null;
        this.aqua$previousWaterlogged = false;
        this.aqua$previousWaterLevel = -1;

        if (cir.getReturnValue() == null || !cir.getReturnValue()) return;
        if (block == null) return;

        World world = (World) (Object) this;
        boolean sourceWater = previous != null && previous.getMaterial() == Material.water && previousMeta == 0;

        if (previous != null && previous != block) {
            if (wasWaterlogged) {
                if (FluidlogManager.isFluidloggable(block)) {
                    // Replacing a waterloggable block with another one keeps the water in the cell.
                    FluidlogManager.setWaterLevel(world, x, y, z, previousWaterLevel);
                } else if (world.isRemote) {
                    FluidlogManager.setWaterLevel(world, x, y, z, -1);
                } else if (block.getMaterial() == Material.air) {
                    // Java Edition leaves a source block behind when a waterlogged block is broken. Flowing water
                    // simply drains away.
                    FluidlogManager.setWaterLevel(world, x, y, z, -1);
                    if (previousWaterLevel == 0) {
                        // Flowing water with source metadata behaves like a freshly placed bucket source: it turns
                        // static on its first tick and can spread normally.
                        world.setBlock(x, y, z, Blocks.flowing_water, 0, 3);
                    }
                } else {
                    FluidlogManager.setWaterLevel(world, x, y, z, -1);
                }
            } else if (FluidlogManager.isFluidloggable(block) && sourceWater) {
                FluidlogManager.setWaterLevel(world, x, y, z, 0);
            }
        }

        if (!world.isRemote) FluidlogManager.scheduleAround(world, x, y, z);
        if (world.isRemote) return;

        if (block != Blocks.soul_sand && block.getMaterial() != Material.water) return;
        if (ConfigHandler.miscellaneousConfig == null || !ConfigHandler.miscellaneousConfig.bubbleColumns) return;
        if (block == com.marrybye.aquaacrobatics.common.block.ModBlocks.bubbleColumn) return;
        if (block == Blocks.soul_sand) {
            if (world.getBlock(x, y + 1, z)
                .getMaterial() == Material.water) {
                world.setBlock(x, y + 1, z, com.marrybye.aquaacrobatics.common.block.ModBlocks.bubbleColumn, 1, 2);
                com.marrybye.aquaacrobatics.AquaAcrobatics.LOGGER
                    .info("Created a bubble column at {}, {}, {}", x, y + 1, z);
            }
        } else if (block.getMaterial() == Material.water) {
            if (world.getBlock(x, y - 1, z) == Blocks.soul_sand) {
                world.setBlock(x, y, z, com.marrybye.aquaacrobatics.common.block.ModBlocks.bubbleColumn, 1, 2);
                com.marrybye.aquaacrobatics.AquaAcrobatics.LOGGER
                    .info("Created a bubble column at {}, {}, {}", x, y, z);
            } else if (world.getBlock(x, y - 1, z) == com.marrybye.aquaacrobatics.common.block.ModBlocks.magmaBlock) {
                world.setBlock(x, y, z, com.marrybye.aquaacrobatics.common.block.ModBlocks.bubbleColumn, 0, 2);
                com.marrybye.aquaacrobatics.AquaAcrobatics.LOGGER
                    .info("Created a bubble column at {}, {}, {}", x, y, z);
            }
        }
    }

    @Inject(method = "isMaterialInBB", require = 0, at = @At("HEAD"), cancellable = true)
    private void aqua$waterloggedInBB(AxisAlignedBB box, Material material, CallbackInfoReturnable<Boolean> cir) {
        if (material == Material.water && FluidlogManager.isAnyWaterloggedInAABB((World) (Object) this, box)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isAABBInMaterial", require = 0, at = @At("HEAD"), cancellable = true)
    private void aqua$waterloggedInAABB(AxisAlignedBB box, Material material, CallbackInfoReturnable<Boolean> cir) {
        if (material == Material.water && FluidlogManager.isAnyWaterloggedInAABB((World) (Object) this, box)) {
            cir.setReturnValue(true);
        }
    }
}
