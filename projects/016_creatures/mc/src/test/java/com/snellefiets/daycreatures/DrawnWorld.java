package com.snellefiets.daycreatures;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.snellefiets.daycreatures.tree.SiteLook;
import com.snellefiets.daycreatures.tree.WaterLook;

/** A flat meadow for tests, the feet are at {@link #FEET}. Trees and walls are drawn into it. */
public class DrawnWorld implements SiteLook, WaterLook {

    public static final int FEET = 64;
    /** So high still water stands in its block. */
    public static final double SOURCE = 8 / 9D;

    private final Map<String, Kind> blocks = new HashMap<>();
    private final Map<String, Double> water = new HashMap<>();
    public final Set<String> seedlings = new HashSet<>();
    public final Set<String> lilyPads = new HashSet<>();
    public int looks;
    /** Everybody has left. */
    public boolean unloaded;

    public void set(int x, int y, int z, Kind kind) {
        blocks.put(x + " " + y + " " + z, kind);
    }

    public void fill(int x0, int y0, int z0, int x1, int y1, int z1, Kind kind) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) set(x, y, z, kind);
    }

    /** Four or five logs, two wide layers of leaves, two narrow ones, like in Minecraft. */
    public DrawnWorld oak(int x, int z, int logs) {
        int top = FEET + logs - 1;
        fill(x - 2, top - 2, z - 2, x + 2, top - 1, z + 2, Kind.LEAVES);
        fill(x - 1, top, z - 1, x + 1, top, z + 1, Kind.LEAVES);
        fill(x - 1, top + 1, z, x + 1, top + 1, z, Kind.LEAVES);
        fill(x, top + 1, z - 1, x, top + 1, z + 1, Kind.LEAVES);
        fill(x, FEET, z, x, top, z, Kind.WOOD);
        return this;
    }

    @Override
    public Kind kind(int x, int y, int z) {
        looks++;
        if (unloaded) return Kind.UNKNOWN;
        Kind kind = blocks.get(x + " " + y + " " + z);
        return kind != null ? kind : y < FEET ? Kind.SOIL : Kind.FREE;
    }

    /** @param level how high it stands, 0 to 1 */
    public void pour(int x, int y, int z, double level) {
        set(x, y, z, Kind.LIQUID);
        water.put(x + " " + y + " " + z, level);
    }

    /** A lake, one block deeper with each block of {@code depth}, filled up to the meadow. */
    public DrawnWorld lake(int x0, int z0, int x1, int z1, int depth) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            for (int down = 1; down <= depth; down++) pour(x, FEET - down, z, SOURCE);
        }
        return this;
    }

    @Override
    public double water(int x, int y, int z) {
        String place = x + " " + y + " " + z;
        return blocks.get(place) == Kind.LIQUID ? water.getOrDefault(place, 0D) : 0;
    }

    @Override
    public boolean isAfloat(int x, int y, int z) {
        return lilyPads.contains(x + " " + y + " " + z);
    }

    @Override
    public int top(int x, int z) {
        if (unloaded) return NOWHERE;
        for (int y = 319; y > 0; y--) {
            Kind kind = blocks.get(x + " " + y + " " + z);
            if (kind != null ? kind != Kind.FREE : y < FEET) return y;
        }
        return NOWHERE;
    }

    @Override
    public boolean loaded(int x, int z) {
        return !unloaded;
    }

    @Override
    public boolean isSeedling(int x, int y, int z) {
        return seedlings.contains(x + " " + y + " " + z);
    }

    @Override
    public boolean isBuilt(int x, int y, int z) {
        return kind(x, y, z) == Kind.SOLID;
    }

    @Override
    public boolean isGrass(int x, int y, int z) {
        return kind(x, y, z) == Kind.SOIL;
    }
}
