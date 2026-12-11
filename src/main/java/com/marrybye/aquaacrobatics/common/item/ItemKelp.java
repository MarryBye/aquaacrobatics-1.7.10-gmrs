package com.marrybye.aquaacrobatics.common.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.AquaCreativeTab;

/**
 * Kelp item: it places a kelp plant and can also be eaten.
 */
public class ItemKelp extends ItemBlock {

    public ItemKelp(Block block) {
        super(block);
        setTextureName("aquaacrobatics:kelp");
        setUnlocalizedName("aquaacrobatics.kelp");
        setCreativeTab(AquaCreativeTab.INSTANCE);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.canEat(false)) {
            player.getFoodStats()
                .addStats(1, 0.3F);
            world.playSoundAtEntity(player, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
            if (!player.capabilities.isCreativeMode) stack.stackSize--;
        }
        return stack;
    }
}
