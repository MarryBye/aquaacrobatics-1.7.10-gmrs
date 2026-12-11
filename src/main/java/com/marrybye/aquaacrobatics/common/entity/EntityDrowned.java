package com.marrybye.aquaacrobatics.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.aquaacrobatics.common.entity.ai.EntityAIDrownedTridentAttack;
import com.marrybye.aquaacrobatics.common.item.ModItems;
import com.marrybye.aquaacrobatics.common.world.AquaBiomes;
import com.marrybye.aquaacrobatics.config.ConfigHandler;

public class EntityDrowned extends EntityMob {

    public EntityDrowned(World world) {
        super(world);
        setSize(0.6F, 1.95F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, false));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, EntityVillager.class, 1.0D, true));
        tasks.addTask(4, new EntityAIDrownedTridentAttack(this, 1.0D, 45, 10.0F));
        tasks.addTask(7, new EntityAIWander(this, 1.0D));
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        if (rand.nextFloat() < 0.25F) {
            setCurrentItemOrArmor(0, new ItemStack(ModItems.trident));
        }
        return data;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(35.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public void onEntityUpdate() {
        super.onEntityUpdate();
        if (isInWater()) setAir(300);
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(posY);
        int z = MathHelper.floor_double(posZ);
        if (ConfigHandler.oceanConfig != null && !ConfigHandler.oceanConfig.spawnDrowned) return false;
        if (worldObj.difficultySetting == EnumDifficulty.PEACEFUL) return false;
        if (worldObj.getEntitiesWithinAABB(EntityDrowned.class, boundingBox.expand(24.0D, 24.0D, 24.0D))
            .size() >= 1) return false;
        // Drowned are a deep water mob. The old check accepted any water block, which let them fill rivers, lakes and
        // shallow seas; the modern rule requires a dark spot at least five blocks below sea level and water below it.
        if (y >= 58) return false;
        if (worldObj.getBlock(x, y, z)
            .getMaterial() != Material.water) return false;
        if (worldObj.getBlock(x, y - 1, z)
            .getMaterial() != Material.water) return false;
        BiomeGenBase biome = worldObj.getBiomeGenForCoords(x, z);
        if (!AquaBiomes.isOcean(biome) && biome != BiomeGenBase.river) return false;
        if (worldObj.getBlockLightValue(x, y, z) > 7) return false;
        return worldObj.checkNoEntityCollision(boundingBox);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (isInWater()) {
            motionY += 0.01D;
            if (motionY > 0.1D) motionY = 0.1D;
        }
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        int flesh = rand.nextInt(3) + looting;
        for (int i = 0; i < flesh; i++) dropItem(Items.rotten_flesh, 1);
        if (rand.nextFloat() < 0.05F + looting * 0.01F) {
            entityDropItem(new ItemStack(ModItems.nautilusShell), 0.0F);
        }
        if (rand.nextFloat() < 0.05F) {
            dropItem(Items.gold_ingot, 1);
        }
        if (getHeldItem() == null && rand.nextFloat() < 0.085F + looting * 0.01F) {
            entityDropItem(new ItemStack(ModItems.trident), 0.0F);
        }
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }
}
