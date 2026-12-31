package com.snellefiets.daycreatures.seat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.snellefiets.daycreatures.DrawnWorld;

/** A flat meadow with things to sit on. */
final class DrawnSeats extends DrawnWorld implements SeatLook {

    private final Map<String, Double> heights = new HashMap<>();
    private final Set<String> hurting = new HashSet<>();
    private final Set<String> covered = new HashSet<>();

    private static String key(int x, int y, int z) {
        return x + " " + y + " " + z;
    }

    /** Something built whose visible top is so high above the bottom of its cell. */
    DrawnSeats build(int x, int y, int z, double height) {
        set(x, y, z, Kind.SOLID);
        heights.put(key(x, y, z), height);
        return this;
    }

    DrawnSeats hurting(int x, int y, int z) {
        hurting.add(key(x, y, z));
        return this;
    }

    /** Something without a collision box that one can see, for example a flower. */
    DrawnSeats plant(int x, int y, int z) {
        covered.add(key(x, y, z));
        return this;
    }

    @Override
    public double[] surface(int x, int y, int z) {
        return new double[] { x + 0.5, y + heights.getOrDefault(key(x, y, z), 1.0), z + 0.5 };
    }

    @Override
    public boolean hurts(int x, int y, int z) {
        return hurting.contains(key(x, y, z));
    }

    @Override
    public boolean isBuilt(int x, int y, int z) {
        return kind(x, y, z) == Kind.SOLID;
    }

    @Override
    public boolean isClear(int x, int y, int z) {
        return kind(x, y, z) == Kind.FREE && !covered.contains(key(x, y, z));
    }
}
