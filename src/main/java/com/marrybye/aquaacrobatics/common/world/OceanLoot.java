package com.marrybye.aquaacrobatics.common.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;

import com.marrybye.aquaacrobatics.common.item.ModItems;

public final class OceanLoot {

    private OceanLoot() {}

    public static void fillBuriedTreasure(TileEntityChest chest, Random random) {
        clear(chest);
        chest.setInventorySlotContents(13, new ItemStack(ModItems.heartOfTheSea));

        int rolls = 5 + random.nextInt(4);
        for (int i = 0; i < rolls; i++) {
            int roll = random.nextInt(100);
            if (roll < 30) put(chest, random, new ItemStack(Items.iron_ingot, 1 + random.nextInt(4)));
            else if (roll < 45) put(chest, random, new ItemStack(Items.gold_ingot, 1 + random.nextInt(4)));
            else if (roll < 55) put(chest, random, new ItemStack(Items.emerald, 4 + random.nextInt(5)));
            else if (roll < 65) put(chest, random, new ItemStack(Items.diamond, 1 + random.nextInt(2)));
            else if (roll < 75) put(chest, random, new ItemStack(ModItems.prismarineCrystals, 1 + random.nextInt(5)));
            else if (roll < 82) put(chest, random, new ItemStack(Blocks.tnt, 1 + random.nextInt(2)));
            else if (roll < 88) put(chest, random, new ItemStack(Items.leather_chestplate));
            else if (roll < 94) put(chest, random, new ItemStack(Items.iron_sword));
            else put(chest, random, new ItemStack(ModItems.cookedFish, 2 + random.nextInt(3), random.nextInt(2)));
        }
        if (random.nextBoolean()) put(chest, random, new ItemStack(ModItems.nautilusShell, 1 + random.nextInt(3)));
    }

    public static void fillRuinChest(TileEntityChest chest, Random random) {
        clear(chest);
        int rolls = 2 + random.nextInt(7);
        for (int i = 0; i < rolls; i++) {
            int roll = random.nextInt(100);
            if (roll < 25) put(chest, random, new ItemStack(Items.coal, 1 + random.nextInt(4)));
            else if (roll < 40) put(chest, random, new ItemStack(Items.gold_nugget, 1 + random.nextInt(3)));
            else if (roll < 52) put(chest, random, new ItemStack(Items.emerald));
            else if (roll < 64) put(chest, random, new ItemStack(Items.rotten_flesh, 1 + random.nextInt(3)));
            else if (roll < 76) put(chest, random, new ItemStack(Items.wheat, 2 + random.nextInt(2)));
            else if (roll < 84) put(chest, random, new ItemStack(Items.leather_chestplate));
            else if (roll < 92) put(chest, random, new ItemStack(Items.golden_helmet));
            else put(chest, random, new ItemStack(ModItems.nautilusShell));
        }
    }

    public static void fillShipwreck(TileEntityChest chest, Random random) {
        clear(chest);
        int rolls = 3 + random.nextInt(4);
        for (int i = 0; i < rolls; i++) {
            int roll = random.nextInt(100);
            if (roll < 45) put(chest, random, new ItemStack(Items.iron_ingot, 1 + random.nextInt(5)));
            else if (roll < 58) put(chest, random, new ItemStack(Items.gold_ingot, 1 + random.nextInt(5)));
            else if (roll < 72) put(chest, random, new ItemStack(Items.emerald, 1 + random.nextInt(5)));
            else if (roll < 80) put(chest, random, new ItemStack(Items.diamond));
            else if (roll < 88) put(chest, random, new ItemStack(Items.experience_bottle, 1 + random.nextInt(3)));
            else if (roll < 95) put(chest, random, new ItemStack(Items.gold_nugget, 1 + random.nextInt(10)));
            else put(chest, random, new ItemStack(Items.dye, 1 + random.nextInt(10), 4));
        }
    }

    private static void clear(TileEntityChest chest) {
        for (int slot = 0; slot < chest.getSizeInventory(); slot++) chest.setInventorySlotContents(slot, null);
    }

    private static void put(TileEntityChest chest, Random random, ItemStack stack) {
        for (int attempt = 0; attempt < 20; attempt++) {
            int slot = random.nextInt(chest.getSizeInventory());
            if (chest.getStackInSlot(slot) == null) {
                chest.setInventorySlotContents(slot, stack);
                return;
            }
        }
    }
}
