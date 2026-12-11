package com.marrybye.aquaacrobatics.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.item.ModItems;
import com.marrybye.aquaacrobatics.config.ConfigHandler;

public class EntityAquaFish extends EntityWaterMob {

    public static final int TYPE_COD = 0;
    public static final int TYPE_SALMON = 1;
    public static final int TYPE_TROPICAL = 2;
    public static final int TYPE_PUFFERFISH = 3;

    private static final int DATA_TYPE = 20;
    private static final int DATA_COLOUR = 22;

    private double swimX;
    private double swimY;
    private double swimZ;

    public EntityAquaFish(World world) {
        super(world);
        setSize(0.55F, 0.35F);
        setType(rand.nextInt(4));
        setColour(rand.nextInt(12));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(DATA_TYPE, (byte) 0);
        dataWatcher.addObject(DATA_COLOUR, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(4.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4D);
    }

    public int getType() {
        return dataWatcher.getWatchableObjectByte(DATA_TYPE) & 3;
    }

    public void setType(int type) {
        dataWatcher.updateObject(DATA_TYPE, (byte) (type & 3));
    }

    public int getColour() {
        return dataWatcher.getWatchableObjectByte(DATA_COLOUR) & 15;
    }

    public void setColour(int colour) {
        dataWatcher.updateObject(DATA_COLOUR, (byte) (colour & 15));
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(posY);
        int z = MathHelper.floor_double(posZ);
        if (ConfigHandler.oceanConfig != null && !ConfigHandler.oceanConfig.spawnFish) return false;
        if (worldObj.getEntitiesWithinAABB(EntityAquaFish.class, boundingBox.expand(16.0D, 16.0D, 16.0D))
            .size() >= 4) return false;
        if (y >= 63) return false;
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
        if (isInWater()) {
            if (ticksExisted % 50 == 0 || swimX == 0.0D && swimY == 0.0D && swimZ == 0.0D) {
                swimX = rand.nextDouble() * 2.0D - 1.0D;
                swimY = (rand.nextDouble() - 0.5D) * 0.5D;
                swimZ = rand.nextDouble() * 2.0D - 1.0D;
            }
            motionX += swimX * 0.004D;
            motionY += swimY * 0.002D;
            motionZ += swimZ * 0.004D;
            motionX = MathHelper.clamp_double(motionX, -0.08D, 0.08D);
            motionY = MathHelper.clamp_double(motionY, -0.04D, 0.04D);
            motionZ = MathHelper.clamp_double(motionZ, -0.08D, 0.08D);
            if (isCollidedHorizontally) {
                swimX = -swimX;
                swimZ = -swimZ;
            }
            if (!worldObj.isRemote && !isInWater()) {
                motionY -= 0.01D;
            }
        } else if (!worldObj.isRemote) {
            motionY -= 0.04D;
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) source.getEntity();
            if (player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem()
                .getItem() == ModItems.trident) {
                amount *= 2.0F;
            }
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void dropFewItems(boolean hitByPlayer, int looting) {
        int count = 1 + rand.nextInt(1 + looting);
        int meta = getType();
        if (isBurning()) {
            if (meta == TYPE_COD || meta == TYPE_SALMON) {
                entityDropItem(new ItemStack(ModItems.cookedFish, count, meta), 0.0F);
            }
        } else {
            entityDropItem(new ItemStack(ModItems.fish, count, meta), 0.0F);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte("FishType", (byte) getType());
        tag.setByte("FishColour", (byte) getColour());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setType(tag.getByte("FishType"));
        setColour(tag.getByte("FishColour"));
    }
}
