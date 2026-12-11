package com.marrybye.aquaacrobatics.common.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.AquaCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemFishFood extends ItemFood {

    public static final int COD = 0;
    public static final int SALMON = 1;
    public static final int TROPICAL = 2;
    public static final int PUFFERFISH = 3;

    private static final String[] NAMES = { "cod", "salmon", "tropical_fish", "pufferfish" };

    private final boolean cooked;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemFishFood(boolean cooked) {
        super(cooked ? 5 : 2, cooked ? 0.6F : 0.4F, false);
        this.cooked = cooked;
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(AquaCreativeTab.INSTANCE);
        setUnlocalizedName(cooked ? "aquaacrobatics.cooked_fish" : "aquaacrobatics.fish");
    }

    @Override
    public int getMetadata(int damage) {
        return damage & 3;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName() + "." + NAMES[stack.getItemDamage() & 3];
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        int count = cooked ? 2 : 4;
        for (int meta = 0; meta < count; meta++) list.add(new ItemStack(item, 1, meta));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[cooked ? 2 : 4];
        for (int i = 0; i < icons.length; i++) {
            String name = cooked ? "cooked_" + NAMES[i] : NAMES[i];
            icons[i] = register.registerIcon("aquaacrobatics:" + name);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIconFromDamage(int damage) {
        int index = damage & 3;
        if (index >= icons.length) index = 0;
        return icons[index];
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);
        int meta = stack.getItemDamage() & 3;
        if (!world.isRemote && meta == PUFFERFISH) {
            player.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 1));
            player.addPotionEffect(new PotionEffect(Potion.hunger.id, 300, 2));
            player.addPotionEffect(new PotionEffect(Potion.confusion.id, 180, 0));
        }
    }
}
