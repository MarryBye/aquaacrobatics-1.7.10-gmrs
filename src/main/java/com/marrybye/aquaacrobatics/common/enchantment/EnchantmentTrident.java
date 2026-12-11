package com.marrybye.aquaacrobatics.common.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

import com.marrybye.aquaacrobatics.common.item.ModItems;

/** Trident-only enchantment with the modern level and cost curve. */
public class EnchantmentTrident extends Enchantment {

    private final int maxLevel;
    private final int minBase;
    private final int perLevel;
    private final int maxBase;
    private final int maxPerLevel;

    public EnchantmentTrident(int id, int weight, String name, int maxLevel, int minBase, int perLevel, int maxBase,
        int maxPerLevel) {
        super(id, weight, EnumEnchantmentType.weapon);
        setName(name);
        this.maxLevel = maxLevel;
        this.minBase = minBase;
        this.perLevel = perLevel;
        this.maxBase = maxBase;
        this.maxPerLevel = maxPerLevel;
    }

    @Override
    public int getMaxLevel() {
        return maxLevel;
    }

    @Override
    public int getMinEnchantability(int level) {
        return minBase + (level - 1) * perLevel;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return maxBase + (level - 1) * maxPerLevel;
    }

    @Override
    public boolean canApply(ItemStack stack) {
        return stack != null && stack.getItem() == ModItems.trident;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return canApply(stack);
    }

    @Override
    public boolean isAllowedOnBooks() {
        return true;
    }

    @Override
    public boolean canApplyTogether(Enchantment other) {
        if (this == ModEnchantments.riptide) {
            return other != ModEnchantments.loyalty && other != ModEnchantments.channeling;
        }
        if (this == ModEnchantments.loyalty || this == ModEnchantments.channeling) {
            return other != ModEnchantments.riptide;
        }
        if (this == ModEnchantments.impaling) {
            return other != Enchantment.sharpness && other != Enchantment.smite
                && other != Enchantment.baneOfArthropods;
        }
        return super.canApplyTogether(other);
    }
}
