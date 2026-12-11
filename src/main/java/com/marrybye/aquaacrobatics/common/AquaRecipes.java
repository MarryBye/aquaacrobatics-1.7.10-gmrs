package com.marrybye.aquaacrobatics.common;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import com.marrybye.aquaacrobatics.common.block.BlockPrismarine;
import com.marrybye.aquaacrobatics.common.block.BlockSponge;
import com.marrybye.aquaacrobatics.common.block.ModBlocks;
import com.marrybye.aquaacrobatics.common.item.ModItems;

import cpw.mods.fml.common.registry.GameRegistry;

public final class AquaRecipes {

    private AquaRecipes() {}

    public static void init() {
        GameRegistry.addRecipe(
            new ItemStack(ModBlocks.prismarine, 1, BlockPrismarine.NORMAL),
            "##",
            "##",
            '#',
            ModItems.prismarineShard);
        GameRegistry.addRecipe(
            new ItemStack(ModBlocks.prismarine, 1, BlockPrismarine.BRICKS),
            "###",
            "###",
            "###",
            '#',
            ModItems.prismarineShard);
        GameRegistry.addRecipe(
            new ItemStack(ModBlocks.prismarine, 1, BlockPrismarine.DARK),
            "SSS",
            "SIS",
            "SSS",
            'S',
            ModItems.prismarineShard,
            'I',
            new ItemStack(Items.dye, 1, 0));
        GameRegistry.addRecipe(
            new ItemStack(ModBlocks.seaLantern),
            "SCS",
            "CCC",
            "SCS",
            'S',
            ModItems.prismarineShard,
            'C',
            ModItems.prismarineCrystals);
        GameRegistry.addRecipe(new ItemStack(ModBlocks.driedKelpBlock), "###", "###", "###", '#', ModItems.driedKelp);
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.driedKelp, 9), ModBlocks.driedKelpBlock);
        GameRegistry.addRecipe(new ItemStack(ModBlocks.magmaBlock), "##", "##", '#', Items.magma_cream);
        GameRegistry.addRecipe(
            new ItemStack(ModBlocks.conduit),
            "###",
            "#X#",
            "###",
            '#',
            ModItems.nautilusShell,
            'X',
            ModItems.heartOfTheSea);

        FurnaceRecipes.smelting()
            .func_151396_a(ModItems.kelp, new ItemStack(ModItems.driedKelp), 0.1F);
        FurnaceRecipes.smelting()
            .func_151394_a(
                new ItemStack(ModBlocks.sponge, 1, BlockSponge.WET),
                new ItemStack(ModBlocks.sponge, 1, BlockSponge.DRY),
                0.15F);
    }
}
