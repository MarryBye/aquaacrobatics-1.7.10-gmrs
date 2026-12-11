package com.marrybye.aquaacrobatics.common.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.marrybye.aquaacrobatics.common.entity.EntityThrownTrident;
import com.marrybye.aquaacrobatics.common.item.ModItems;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Melee impaling bonus; the thrown trident adds its own bonus in onImpact. */
public class TridentHandler {

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.source.getSourceOfDamage() instanceof EntityThrownTrident) return;
        Entity source = event.source.getEntity();
        if (!(source instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) source;
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || held.getItem() != ModItems.trident) return;
        EntityLivingBase target = event.entityLiving;
        if (target == null || !ModEnchantments.isAquatic(target)) return;
        event.ammount += 2.5F * ModEnchantments.impaling(held);
    }
}
