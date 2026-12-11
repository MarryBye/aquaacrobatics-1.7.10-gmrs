package com.marrybye.aquaacrobatics.client.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.aquaacrobatics.client.model.ModelCod;
import com.marrybye.aquaacrobatics.client.model.ModelPufferfish;
import com.marrybye.aquaacrobatics.client.model.ModelSalmon;
import com.marrybye.aquaacrobatics.client.model.ModelTropicalFish;
import com.marrybye.aquaacrobatics.common.entity.EntityAquaFish;

public class RenderAquaFish extends RenderLiving {

    private static final ResourceLocation[] TEXTURES = {
        new ResourceLocation("aquaacrobatics:textures/entity/fish/cod.png"),
        new ResourceLocation("aquaacrobatics:textures/entity/fish/salmon.png"),
        new ResourceLocation("aquaacrobatics:textures/entity/fish/tropical_a.png"),
        new ResourceLocation("aquaacrobatics:textures/entity/fish/pufferfish.png") };

    private static final int[] DYE_COLOURS = { 0xFFFFFF, 0xFFA500, 0xFF00FF, 0x87CEEB, 0xFFFF00, 0x7FFF00, 0xFFC0CB,
        0x808080, 0xC0C0C0, 0x00FFFF, 0x800080, 0x0000FF, 0x8B4513, 0x008000, 0xFF0000, 0x000000 };

    private final ModelCod cod = new ModelCod();
    private final ModelSalmon salmon = new ModelSalmon();
    private final ModelTropicalFish tropical = new ModelTropicalFish();
    private final ModelPufferfish puffer = new ModelPufferfish();

    public RenderAquaFish() {
        super(new ModelCod(), 0.2F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityAquaFish fish = (EntityAquaFish) entity;
        switch (fish.getType()) {
            case EntityAquaFish.TYPE_SALMON:
                mainModel = salmon;
                break;
            case EntityAquaFish.TYPE_TROPICAL:
                mainModel = tropical;
                break;
            case EntityAquaFish.TYPE_PUFFERFISH:
                mainModel = puffer;
                break;
            default:
                mainModel = cod;
                break;
        }
        if (fish.getType() == EntityAquaFish.TYPE_TROPICAL) {
            int colour = DYE_COLOURS[fish.getColour() & 15];
            GL11.glColor3f(((colour >> 16) & 255) / 255.0F, ((colour >> 8) & 255) / 255.0F, (colour & 255) / 255.0F);
        }
        super.doRender(entity, x, y, z, yaw, partialTicks);
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURES[((EntityAquaFish) entity).getType() & 3];
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float bodyYaw, float partialTicks) {
        super.rotateCorpse(entity, age, bodyYaw, partialTicks);
        EntityAquaFish fish = (EntityAquaFish) entity;
        float time = entity.ticksExisted + partialTicks;
        if (fish.getType() == EntityAquaFish.TYPE_PUFFERFISH) {
            GL11.glTranslatef(0.0F, (float) Math.cos(time * 0.05F) * 0.08F, 0.0F);
        } else {
            boolean inWater = entity.isInWater() || entity.worldObj
                .getBlock(
                    net.minecraft.util.MathHelper.floor_double(entity.posX),
                    net.minecraft.util.MathHelper.floor_double(entity.posY + 0.1D),
                    net.minecraft.util.MathHelper.floor_double(entity.posZ))
                .getMaterial() == net.minecraft.block.material.Material.water;
            float amplitude = 1.0F;
            float angle = 1.0F;
            if (fish.getType() == EntityAquaFish.TYPE_SALMON && !inWater) {
                amplitude = 1.3F;
                angle = 1.7F;
            }
            GL11.glRotatef(amplitude * 4.3F * (float) Math.sin(angle * 0.6F * time), 0.0F, 1.0F, 0.0F);
            if (!inWater && entity.onGround) {
                float tx = fish.getType() == EntityAquaFish.TYPE_COD ? 0.1F : 0.2F;
                GL11.glTranslatef(tx, 0.1F, fish.getType() == EntityAquaFish.TYPE_COD ? -0.1F : 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            }
        }
    }
}
