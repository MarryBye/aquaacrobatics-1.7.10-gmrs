package com.marrybye.aquaacrobatics.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.aquaacrobatics.common.item.ModItems;
import com.marrybye.aquaacrobatics.common.world.AquaBiomes;
import com.marrybye.aquaacrobatics.config.ConfigHandler;

public class EntityGuardian extends EntityWaterMob {

    private static final int DATA_ELDER = 21;

    private int beamCooldown;
    private boolean elder;

    public EntityGuardian(World world) {
        super(world);
        setSize(0.85F, 0.85F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(5, new net.minecraft.entity.ai.EntityAIWander(this, 1.0D));
        // 1.7.10 target goals must live in targetTasks. The old code put the target goal in the ordinary task list,
        // so the guardian never selected a player and its beam code never fired.
        targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, false));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(DATA_ELDER, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        // EntityWaterMob extends EntityCreature, not EntityMob, so attack damage is not registered by default.
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(elder ? 80.0D : 30.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(elder ? 8.0D : 6.0D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0D);
    }

    public boolean isElder() {
        return dataWatcher.getWatchableObjectByte(DATA_ELDER) != 0;
    }

    public void setElder(boolean elder) {
        this.elder = elder;
        dataWatcher.updateObject(DATA_ELDER, (byte) (elder ? 1 : 0));
        setSize(elder ? 1.7F : 0.85F, elder ? 1.7F : 0.85F);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(elder ? 80.0D : 30.0D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(elder ? 8.0D : 6.0D);
        setHealth(getMaxHealth());
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(posY);
        int z = MathHelper.floor_double(posZ);
        if (ConfigHandler.oceanConfig != null && !ConfigHandler.oceanConfig.spawnGuardians) return false;
        if (worldObj.getEntitiesWithinAABB(EntityGuardian.class, boundingBox.expand(32.0D, 32.0D, 32.0D))
            .size() >= 1) return false;
        if (y >= 53) return false;
        BiomeGenBase biome = worldObj.getBiomeGenForCoords(x, z);
        if (!AquaBiomes.isDeep(biome)) return false;
        return worldObj.getBlock(x, y, z)
            .getMaterial() == Material.water
            && worldObj.getBlock(x, y + 1, z)
                .getMaterial() == Material.water
            && worldObj.checkNoEntityCollision(boundingBox);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) return;
        if (isInWater()) {
            motionY += 0.005D;
            if (motionY > 0.06D) motionY = 0.06D;
        }
        EntityLivingBase target = getAttackTarget();
        if (target != null && target.isEntityAlive()) {
            double distance = getDistanceSqToEntity(target);
            if (distance < 1024.0D) {
                getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
                if (beamCooldown-- <= 0) {
                    beamCooldown = isElder() ? 50 : 70;
                    target.attackEntityFrom(DamageSource.causeMobDamage(this), isElder() ? 4.0F : 2.0F);
                    double beamDistance = Math.sqrt(distance);
                    double beamX = (target.posX - posX) / beamDistance;
                    double beamY = (target.posY + target.getEyeHeight() * 0.5D - (posY + getEyeHeight()))
                        / beamDistance;
                    double beamZ = (target.posZ - posZ) / beamDistance;
                    for (int i = 1; i < beamDistance; i++) {
                        worldObj.spawnParticle(
                            "bubble",
                            posX + beamX * i,
                            posY + getEyeHeight() + beamY * i,
                            posZ + beamZ * i,
                            0.0D,
                            0.0D,
                            0.0D);
                    }
                    for (int i = 0; i < 8; i++) {
                        double dx = (rand.nextDouble() - 0.5D) * 0.5D;
                        double dy = (rand.nextDouble() - 0.5D) * 0.5D;
                        double dz = (rand.nextDouble() - 0.5D) * 0.5D;
                        worldObj.spawnParticle(
                            "bubble",
                            posX + dx,
                            posY + getEyeHeight() + dy,
                            posZ + dz,
                            0.0D,
                            0.0D,
                            0.0D);
                    }
                }
            }
            if (distance > 4.0D) {
                getNavigator().tryMoveToEntityLiving(target, 1.0D);
            }
        }
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        int shards = 1 + rand.nextInt(2 + looting);
        for (int i = 0; i < shards; i++) {
            entityDropItem(new ItemStack(ModItems.prismarineShard), 0.0F);
        }
        if (rand.nextBoolean()) {
            entityDropItem(new ItemStack(ModItems.prismarineCrystals), 0.0F);
        }
        if (isElder()) {
            entityDropItem(ModBlocksProxy.wetSponge(), 0.0F);
            if (rand.nextBoolean()) entityDropItem(ModBlocksProxy.drySponge(), 0.0F);
        } else if (rand.nextFloat() < 0.025F + looting * 0.01F) {
            entityDropItem(ModBlocksProxy.drySponge(), 0.0F);
        }
    }

    @Override
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Elder", isElder());
    }

    @Override
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setElder(tag.getBoolean("Elder"));
    }

    private static final class ModBlocksProxy {

        static ItemStack wetSponge() {
            return new ItemStack(com.marrybye.aquaacrobatics.common.block.ModBlocks.sponge, 1, 1);
        }

        static ItemStack drySponge() {
            return new ItemStack(com.marrybye.aquaacrobatics.common.block.ModBlocks.sponge, 1, 0);
        }
    }
}
