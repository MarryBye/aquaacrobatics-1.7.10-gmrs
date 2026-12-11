package com.marrybye.aquaacrobatics.common.block;

import net.minecraft.block.Block;

import com.marrybye.aquaacrobatics.common.AquaCreativeTab;
import com.marrybye.aquaacrobatics.common.item.ItemBlockMetadata;

import cpw.mods.fml.common.registry.GameRegistry;

public final class ModBlocks {

    public static Block coralBlock;
    public static Block coralPlant;
    public static Block coralFan;
    public static Block kelp;
    public static Block seagrass;
    public static Block seaPickle;
    public static Block prismarine;
    public static Block seaLantern;
    public static Block sponge;
    public static Block driedKelpBlock;
    public static Block magmaBlock;
    public static Block bubbleColumn;
    public static Block conduit;

    private ModBlocks() {}

    public static void init() {
        coralBlock = new BlockCoral().setBlockName("coral_block")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(coralBlock, ItemBlockMetadata.class, "coral_block");

        coralPlant = new BlockCoralPlant().setBlockName("coral_plant")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(coralPlant, ItemBlockMetadata.class, "coral_plant");

        coralFan = new BlockCoralFan().setBlockName("coral_fan")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(coralFan, ItemBlockMetadata.class, "coral_fan");

        kelp = new BlockKelp().setBlockName("kelp");
        GameRegistry.registerBlock(kelp, com.marrybye.aquaacrobatics.common.item.ItemKelp.class, "kelp");
        kelp.setCreativeTab(AquaCreativeTab.INSTANCE);

        seagrass = new BlockSeagrass().setBlockName("seagrass")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(seagrass, ItemBlockMetadata.class, "seagrass");

        seaPickle = new BlockSeaPickle().setBlockName("sea_pickle")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(seaPickle, ItemBlockMetadata.class, "sea_pickle");

        prismarine = new BlockPrismarine().setBlockName("prismarine")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(prismarine, ItemBlockMetadata.class, "prismarine");

        seaLantern = new BlockSeaLantern().setBlockName("sea_lantern")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(seaLantern, "sea_lantern");

        sponge = new BlockSponge().setBlockName("sponge")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(sponge, ItemBlockMetadata.class, "sponge");

        driedKelpBlock = new BlockDriedKelp().setBlockName("dried_kelp_block")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(driedKelpBlock, "dried_kelp_block");

        magmaBlock = new BlockMagma().setBlockName("magma_block")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(magmaBlock, "magma_block");

        bubbleColumn = new BlockBubbleColumn().setBlockName("bubble_column");
        GameRegistry.registerBlock(bubbleColumn, "bubble_column");

        conduit = new BlockConduit().setBlockName("conduit")
            .setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerBlock(conduit, "conduit");
    }
}
