package com.snellefiets.daycreatures.place;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** All remains that lie around in one world. */
public final class Leftovers {

    private final List<EntityRemains> all = new ArrayList<>();

    void add(EntityRemains one) {
        if (!all.contains(one)) all.add(one);
    }

    /** @return the closest ones, in blocks, {@code null} if there are none */
    public EntityRemains closest(double x, double z, double within, Predicate<EntityRemains> counts) {
        all.removeIf(one -> one.isRemoved());
        EntityRemains closest = null;
        double shortest = within;
        for (EntityRemains one : all) {
            double distance = Math.hypot(one.getX() - x, one.getZ() - z);
            if (distance > shortest || !counts.test(one)) continue;
            shortest = distance;
            closest = one;
        }
        return closest;
    }

    public boolean areNear(double x, double z, double within) {
        return closest(x, z, within, one -> true) != null;
    }
}
