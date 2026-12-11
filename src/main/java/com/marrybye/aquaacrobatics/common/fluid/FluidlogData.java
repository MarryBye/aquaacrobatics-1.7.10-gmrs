package com.marrybye.aquaacrobatics.common.fluid;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.WorldSavedData;

/**
 * Per-world water state of waterloggable blocks.
 *
 * <p>
 * The value is the liquid metadata the cell would have if it were a real liquid block: 0 for a source, 1-7 for a
 * flowing level and 8+ for falling water. Keeping a level instead of a boolean lets the vanilla liquid algorithm see
 * and update water inside fences, slabs and stairs exactly like a normal water block.
 *
 * <p>
 * Chunk meshing reads this map from worker threads while the game thread syncs waterlogged positions, so it has to be
 * concurrent.
 */
public class FluidlogData extends WorldSavedData {

    private final Map<Long, Byte> levels = new ConcurrentHashMap<>();

    public FluidlogData(String name) {
        super(name);
    }

    public boolean contains(long key) {
        return levels.containsKey(key);
    }

    public int level(long key) {
        Byte level = levels.get(key);
        return level == null ? -1 : level & 0xFF;
    }

    /**
     * Stores a water level and returns true when the stored value changed.
     */
    public boolean setLevel(long key, int level) {
        byte value = (byte) (level & 0xFF);
        Byte previous = levels.put(key, value);
        if (previous == null || previous.byteValue() != value) {
            markDirty();
            return true;
        }
        return false;
    }

    public boolean remove(long key) {
        if (levels.remove(key) != null) {
            markDirty();
            return true;
        }
        return false;
    }

    public Set<Long> positions() {
        return levels.keySet();
    }

    public static long key(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }

    public static int x(long key) {
        int value = (int) (key >> 38) & 0x3FFFFFF;
        return (value & 0x2000000) != 0 ? value | ~0x3FFFFFF : value;
    }

    public static int z(long key) {
        int value = (int) (key >> 12) & 0x3FFFFFF;
        return (value & 0x2000000) != 0 ? value | ~0x3FFFFFF : value;
    }

    public static int y(long key) {
        return (int) (key & 0xFFF);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        levels.clear();
        NBTTagList list = tag.getTagList("positions", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            int level = entry.hasKey("level") ? entry.getInteger("level") : 0;
            levels.put(key(entry.getInteger("x"), entry.getInteger("y"), entry.getInteger("z")), (byte) level);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<Long, Byte> entry : levels.entrySet()) {
            NBTTagCompound value = new NBTTagCompound();
            value.setInteger("x", x(entry.getKey()));
            value.setInteger("y", y(entry.getKey()));
            value.setInteger("z", z(entry.getKey()));
            value.setInteger("level", entry.getValue() & 0xFF);
            list.appendTag(value);
        }
        tag.setTag("positions", list);
    }
}
