package com.marrybye.aquaacrobatics.common.item;

import net.minecraft.item.Item;

import com.marrybye.aquaacrobatics.common.AquaCreativeTab;
import com.marrybye.aquaacrobatics.common.block.ModBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

public final class ModItems {

    public static Item prismarineShard;
    public static Item prismarineCrystals;
    public static Item nautilusShell;
    public static Item heartOfTheSea;
    public static Item trident;
    public static Item fish;
    public static Item cookedFish;
    public static Item driedKelp;
    public static Item kelp;
    public static Item seagrass;
    public static Item seaPickle;

    private ModItems() {}

    public static void init() {
        prismarineShard = new ItemAqua("prismarine_shard");
        GameRegistry.registerItem(prismarineShard, "prismarine_shard");

        prismarineCrystals = new ItemAqua("prismarine_crystals");
        GameRegistry.registerItem(prismarineCrystals, "prismarine_crystals");

        nautilusShell = new ItemAqua("nautilus_shell");
        GameRegistry.registerItem(nautilusShell, "nautilus_shell");

        heartOfTheSea = new ItemAqua("heart_of_the_sea");
        GameRegistry.registerItem(heartOfTheSea, "heart_of_the_sea");

        trident = new ItemTrident();
        GameRegistry.registerItem(trident, "trident");

        fish = new ItemFishFood(false);
        GameRegistry.registerItem(fish, "fish");

        cookedFish = new ItemFishFood(true);
        GameRegistry.registerItem(cookedFish, "cooked_fish");

        driedKelp = new ItemDriedKelp().setCreativeTab(AquaCreativeTab.INSTANCE);
        GameRegistry.registerItem(driedKelp, "dried_kelp");

        kelp = Item.getItemFromBlock(ModBlocks.kelp);
        seagrass = Item.getItemFromBlock(ModBlocks.seagrass);
        seaPickle = Item.getItemFromBlock(ModBlocks.seaPickle);
    }
}
