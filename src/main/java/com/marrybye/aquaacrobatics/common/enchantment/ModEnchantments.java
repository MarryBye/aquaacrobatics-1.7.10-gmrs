package com.marrybye.aquaacrobatics.common.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.item.ItemStack;

import com.marrybye.aquaacrobatics.AquaAcrobatics;
import com.marrybye.aquaacrobatics.common.entity.EntityDrowned;

public final class ModEnchantments {

    public static Enchantment loyalty;
    public static Enchantment impaling;
    public static Enchantment riptide;
    public static Enchantment channeling;

    private static boolean initialised;

    private ModEnchantments() {}

    public static void init() {
        if (initialised) return;
        int[] ids = findFreeIds(4);
        if (ids == null) {
            AquaAcrobatics.LOGGER.error("Not enough free enchantment ids for the trident enchantments.");
            return;
        }

        // Costs and weights match the modern enchantment data files.
        loyalty = new EnchantmentTrident(ids[0], 5, "aquaacrobatics.loyalty", 3, 12, 7, 50, 0);
        impaling = new EnchantmentTrident(ids[1], 2, "aquaacrobatics.impaling", 5, 1, 8, 21, 8);
        riptide = new EnchantmentTrident(ids[2], 2, "aquaacrobatics.riptide", 3, 17, 7, 50, 0);
        channeling = new EnchantmentTrident(ids[3], 1, "aquaacrobatics.channeling", 1, 25, 0, 50, 0);

        Enchantment.addToBookList(loyalty);
        Enchantment.addToBookList(impaling);
        Enchantment.addToBookList(riptide);
        Enchantment.addToBookList(channeling);
        initialised = true;
    }

    private static int[] findFreeIds(int count) {
        int[] ids = new int[count];
        int found = 0;
        for (int id = 128; id < Enchantment.enchantmentsList.length && found < count; id++) {
            if (Enchantment.enchantmentsList[id] == null) ids[found++] = id;
        }
        return found == count ? ids : null;
    }

    public static int level(Enchantment enchantment, ItemStack stack) {
        if (enchantment == null || stack == null) return 0;
        return EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, stack);
    }

    public static int loyalty(ItemStack stack) {
        return level(loyalty, stack);
    }

    public static int impaling(ItemStack stack) {
        return level(impaling, stack);
    }

    public static int riptide(ItemStack stack) {
        return level(riptide, stack);
    }

    public static int channeling(ItemStack stack) {
        return level(channeling, stack);
    }

    /**
     * 1.13's {@code #minecraft:sensitive_to_impaling} covers water mobs and drowned. 1.7.10 has no entity tags, so
     * the two useful base classes stand in for the tag.
     */
    public static boolean isAquatic(Entity entity) {
        return entity instanceof EntityWaterMob || entity instanceof EntityDrowned;
    }

    public static boolean isInitialised() {
        return initialised;
    }
}
