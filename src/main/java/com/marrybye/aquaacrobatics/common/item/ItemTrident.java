package com.marrybye.aquaacrobatics.common.item;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.AquaCreativeTab;
import com.marrybye.aquaacrobatics.common.enchantment.ModEnchantments;
import com.marrybye.aquaacrobatics.common.entity.EntityThrownTrident;
import com.marrybye.aquaacrobatics.config.ConfigHandler;

public class ItemTrident extends ItemSword {

    public ItemTrident() {
        super(ToolMaterial.EMERALD);
        setMaxDamage(250);
        setTextureName("aquaacrobatics:trident");
        setUnlocalizedName("aquaacrobatics.trident");
        setCreativeTab(AquaCreativeTab.INSTANCE);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!isEnabled()) return stack;
        int riptide = ModEnchantments.riptide(stack);
        if (riptide > 0 && !player.isInWater() && !player.isWet()) return stack;
        player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int timeLeft) {
        if (!isEnabled()) return;
        int charge = getMaxItemUseDuration(stack) - timeLeft;
        if (charge < 10) return;

        int riptide = ModEnchantments.riptide(stack);
        if (riptide > 0) {
            if (!player.isInWater() && !player.isWet()) return;
            performRiptide(world, player, stack, riptide);
            if (!world.isRemote) stack.damageItem(1, player);
            return;
        }

        if (world.isRemote) return;

        EntityThrownTrident trident = new EntityThrownTrident(world, player, stack.copy());
        float pitch = player.rotationPitch / 180.0F * (float) Math.PI;
        float yaw = player.rotationYaw / 180.0F * (float) Math.PI;
        trident.setThrowableHeading(
            -MathHelper.sin(yaw) * MathHelper.cos(pitch),
            -MathHelper.sin(pitch),
            MathHelper.cos(yaw) * MathHelper.cos(pitch),
            2.5F,
            1.0F);
        world.spawnEntityInWorld(trident);
        world.playSoundAtEntity(player, "random.bow", 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F));
        player.swingItem();
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
            if (stack.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
        }
    }

    private static void performRiptide(World world, EntityPlayer player, ItemStack stack, int level) {
        float strength = 1.5F + (level - 1) * 0.75F;
        float pitch = player.rotationPitch / 180.0F * (float) Math.PI;
        float yaw = player.rotationYaw / 180.0F * (float) Math.PI;
        float dx = -MathHelper.sin(yaw) * MathHelper.cos(pitch);
        float dy = -MathHelper.sin(pitch);
        float dz = MathHelper.cos(yaw) * MathHelper.cos(pitch);
        player.motionX += dx * strength;
        player.motionY += dy * strength;
        player.motionZ += dz * strength;
        player.fallDistance = 0.0F;
        if (player.onGround) player.motionY += 1.2D;
        if (!world.isRemote) {
            world.playSoundAtEntity(player, "random.bow", 1.0F, 0.7F);

            // The modern spin attack damages nearby mobs on the way out. Impaling is added by TridentHandler.
            AxisAlignedBB area = player.boundingBox.expand(2.0D, 2.0D, 2.0D);
            @SuppressWarnings("unchecked")
            List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(player, area);
            for (Entity entity : entities) {
                if (!(entity instanceof EntityLivingBase) || entity == player) continue;
                EntityLivingBase target = (EntityLivingBase) entity;
                if (!target.isEntityAlive()) continue;
                target.attackEntityFrom(DamageSource.causePlayerDamage(player), 8.0F);
            }
        }
    }

    public static boolean hasLoyalty(ItemStack stack) {
        return ModEnchantments.loyalty(stack) > 0;
    }

    private static boolean isEnabled() {
        return ConfigHandler.oceanConfig == null || ConfigHandler.oceanConfig.enableTrident;
    }
}
