package com.marrybye.aquaacrobatics.common.block;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.aquaacrobatics.common.util.WaterHelper;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Coral fan. Rendered as a cross; the wall and floor variants share one texture.
 */
public class BlockCoralFan extends BlockCoralPlant {

    @SideOnly(Side.CLIENT)
    private IIcon[] fanIcons;

    public BlockCoralFan() {
        super();
        setBlockBounds(0.15F, 0.0F, 0.15F, 0.85F, 0.8F, 0.85F);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        if (!WaterHelper.isTouchingWater(world, x, y, z)) return false;
        if (world.getBlock(x, y - 1, z)
            .isSideSolid(world, x, y - 1, z, net.minecraftforge.common.util.ForgeDirection.UP)) return true;
        for (int side = 2; side < 6; side++) {
            int nx = x + (side == 4 ? -1 : side == 5 ? 1 : 0);
            int nz = z + (side == 2 ? -1 : side == 3 ? 1 : 0);
            if (world.getBlock(nx, y, nz)
                .isSideSolid(
                    world,
                    nx,
                    y,
                    nz,
                    side == 4 ? net.minecraftforge.common.util.ForgeDirection.EAST
                        : side == 5 ? net.minecraftforge.common.util.ForgeDirection.WEST
                            : side == 2 ? net.minecraftforge.common.util.ForgeDirection.SOUTH
                                : net.minecraftforge.common.util.ForgeDirection.NORTH)) {
                return true;
            }
        }
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        String[] names = { "tube", "brain", "bubble", "fire", "horn" };
        fanIcons = new IIcon[COLOURS * 2];
        for (int i = 0; i < COLOURS; i++) {
            fanIcons[i] = register.registerIcon("aquaacrobatics:" + names[i] + "_coral_fan");
            fanIcons[i + COLOURS] = register.registerIcon("aquaacrobatics:dead_" + names[i] + "_coral_fan");
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        int safe = meta & 15;
        if (safe >= fanIcons.length) safe = 0;
        return fanIcons[safe];
    }
}
