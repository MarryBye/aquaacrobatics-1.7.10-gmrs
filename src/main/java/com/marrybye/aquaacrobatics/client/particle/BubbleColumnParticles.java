package com.marrybye.aquaacrobatics.client.particle;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class BubbleColumnParticles {

    private BubbleColumnParticles() {}

    public static void spawn(World world, int x, int y, int z, boolean up, Random random) {
        double dx = x + 0.2D + random.nextDouble() * 0.6D;
        double dz = z + 0.2D + random.nextDouble() * 0.6D;

        if (up) {
            Minecraft.getMinecraft().effectRenderer
                .addEffect(new ParticleBubbleColumnUp(world, dx, y + 0.2D, dz, 0.0D, 0.05D, 0.0D));
        } else {
            Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleCurrentDown(world, dx, y + 0.8D, dz));
        }
    }
}
