package com.marrybye.aquaacrobatics.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.enchantment.ModEnchantments;
import com.marrybye.aquaacrobatics.common.item.ModItems;

public class EntityThrownTrident extends EntityThrowable {

    private ItemStack trident = new ItemStack(ModItems.trident);
    private boolean returning;
    private boolean stuck;
    private boolean dealtDamage;
    private boolean creative;
    private int stuckTicks;

    public EntityThrownTrident(World world) {
        super(world);
    }

    public EntityThrownTrident(World world, EntityLivingBase thrower, ItemStack stack) {
        super(world, thrower);
        if (stack != null) trident = stack.copy();
        trident.stackSize = 1;
        if (thrower instanceof EntityPlayer) {
            creative = ((EntityPlayer) thrower).capabilities.isCreativeMode;
        }
    }

    @Override
    protected float getGravityVelocity() {
        return 0.035F;
    }

    @Override
    public void onUpdate() {
        if (returning) {
            updateReturning();
            return;
        }
        if (stuck) {
            stuckTicks++;
            int loyalty = ModEnchantments.loyalty(trident);
            if (loyalty > 0 && stuckTicks > 4) {
                startReturning();
            } else if (stuckTicks > 120) {
                dropAndDie();
            }
            return;
        }
        super.onUpdate();
    }

    private void startReturning() {
        returning = true;
        stuck = false;
        stuckTicks = 0;
        noClip = true;
        motionX = motionY = motionZ = 0.0D;
    }

    private void updateReturning() {
        EntityLivingBase owner = getThrower();
        if (owner == null || !owner.isEntityAlive()) {
            dropAndDie();
            return;
        }
        int loyalty = Math.max(1, ModEnchantments.loyalty(trident));
        double dx = owner.posX - posX;
        double dy = owner.posY + owner.getEyeHeight() - posY;
        double dz = owner.posZ - posZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < owner.width + 1.0D) {
            if (creative) {
                setDead();
                return;
            }
            if (owner instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) owner;
                if (!player.inventory.addItemStackToInventory(trident.copy())) {
                    player.dropPlayerItemWithRandomChoice(trident.copy(), false);
                }
            } else {
                entityDropItem(trident.copy(), 0.0F);
            }
            setDead();
            return;
        }

        noClip = true;
        lastTickPosX = posX;
        lastTickPosY = posY;
        lastTickPosZ = posZ;
        posY += dy * 0.015D * loyalty;
        double acceleration = 0.05D * loyalty;
        motionX = motionX * 0.95D + dx / distance * acceleration;
        motionY = motionY * 0.95D + dy / distance * acceleration;
        motionZ = motionZ * 0.95D + dz / distance * acceleration;
        rotationYaw = (float) (Math.atan2(motionX, motionZ) * 180.0D / Math.PI);
        rotationPitch = (float) (Math.atan2(motionY, Math.sqrt(motionX * motionX + motionZ * motionZ)) * 180.0D
            / Math.PI);
        setPosition(posX + motionX, posY + motionY, posZ + motionZ);
    }

    @Override
    protected void onImpact(MovingObjectPosition result) {
        if (result.entityHit != null) {
            if (dealtDamage) return;
            dealtDamage = true;
            float damage = 8.0F;
            if (ModEnchantments.isAquatic(result.entityHit)) {
                damage += 2.5F * ModEnchantments.impaling(trident);
            }
            result.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), damage);
            if (!worldObj.isRemote) {
                strikeLightning(result.entityHit.posX, result.entityHit.posY, result.entityHit.posZ);
            }
            if (ModEnchantments.loyalty(trident) > 0) {
                startReturning();
            } else {
                dropAndDie();
            }
            return;
        }

        // Block impact. EntityThrowable has no public ground state for a custom projectile, so keep our own.
        stuck = true;
        stuckTicks = 0;
        motionX = motionY = motionZ = 0.0D;
        posX = result.hitVec.xCoord;
        posY = result.hitVec.yCoord;
        posZ = result.hitVec.zCoord;
    }

    private void strikeLightning(double x, double y, double z) {
        if (ModEnchantments.channeling(trident) <= 0) return;
        if (!worldObj.isThundering()) return;
        int bx = MathHelper.floor_double(x);
        int by = MathHelper.floor_double(y);
        int bz = MathHelper.floor_double(z);
        if (!worldObj.canBlockSeeTheSky(bx, by, bz)) return;
        worldObj.addWeatherEffect(new EntityLightningBolt(worldObj, x, y, z));
    }

    private void dropAndDie() {
        if (!worldObj.isRemote && !creative) entityDropItem(trident.copy(), 0.0F);
        setDead();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (trident != null) {
            NBTTagCompound item = new NBTTagCompound();
            trident.writeToNBT(item);
            tag.setTag("Trident", item);
        }
        tag.setBoolean("Returning", returning);
        tag.setBoolean("Stuck", stuck);
        tag.setBoolean("DealtDamage", dealtDamage);
        tag.setBoolean("Creative", creative);
        tag.setInteger("StuckTicks", stuckTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("Trident")) {
            ItemStack loaded = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Trident"));
            if (loaded != null) trident = loaded;
        }
        if (trident == null) trident = new ItemStack(ModItems.trident);
        returning = tag.getBoolean("Returning");
        stuck = tag.getBoolean("Stuck");
        dealtDamage = tag.getBoolean("DealtDamage");
        creative = tag.getBoolean("Creative");
        stuckTicks = tag.getInteger("StuckTicks");
        noClip = returning;
    }
}
