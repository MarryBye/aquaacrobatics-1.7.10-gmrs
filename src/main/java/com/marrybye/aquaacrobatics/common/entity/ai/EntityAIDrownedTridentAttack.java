package com.marrybye.aquaacrobatics.common.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import com.marrybye.aquaacrobatics.common.entity.EntityDrowned;
import com.marrybye.aquaacrobatics.common.entity.EntityThrownTrident;
import com.marrybye.aquaacrobatics.common.item.ModItems;

public class EntityAIDrownedTridentAttack extends EntityAIBase {

    private final EntityDrowned attacker;
    private final double speed;
    private final int cooldown;
    private final float maxDistance;
    private int timer;

    public EntityAIDrownedTridentAttack(EntityDrowned attacker, double speed, int cooldown, float maxDistance) {
        this.attacker = attacker;
        this.speed = speed;
        this.cooldown = cooldown;
        this.maxDistance = maxDistance;
        setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = attacker.getAttackTarget();
        if (target == null || !target.isEntityAlive()) return false;
        double distance = attacker.getDistanceSqToEntity(target);
        return distance > 9.0D && distance < maxDistance * maxDistance && attacker.canEntityBeSeen(target);
    }

    @Override
    public boolean continueExecuting() {
        return shouldExecute() && timer <= cooldown * 2;
    }

    @Override
    public void startExecuting() {
        timer = 0;
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = attacker.getAttackTarget();
        if (target == null) return;
        attacker.getLookHelper()
            .setLookPositionWithEntity(target, 30.0F, 30.0F);
        if (timer++ < 10) return;
        if (timer % 8 != 0) return;
        if (attacker.getDistanceSqToEntity(target) > 4.0D) {
            EntityThrowable trident = new EntityThrownTrident(
                attacker.worldObj,
                attacker,
                new ItemStack(ModItems.trident));
            double dx = target.posX - attacker.posX;
            double dy = target.posY + target.getEyeHeight() - 0.1D - trident.posY;
            double dz = target.posZ - attacker.posZ;
            float spread = MathHelper.sqrt_double(dx * dx + dz * dz) * 0.02F;
            trident.setThrowableHeading(dx, dy, dz, 1.6F, spread);
            attacker.worldObj.spawnEntityInWorld(trident);
        }
        if (timer > cooldown) timer = 0;
        attacker.getNavigator()
            .tryMoveToEntityLiving(target, speed);
    }
}
