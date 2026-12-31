package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Things in the world, sorted by where they are, so that nobody has to look at all of them. */
final class SectorMap<T> {

    private final Map<Sector, List<T>> sectors = new HashMap<>();

    void add(double x, double z, T one) {
        sectors.computeIfAbsent(Sector.at(x, z), sector -> new ArrayList<>())
            .add(one);
    }

    /** @param x and z as they were when it was added */
    void remove(double x, double z, T one) {
        Sector sector = Sector.at(x, z);
        List<T> there = sectors.get(sector);
        if (there != null && there.remove(one) && there.isEmpty()) sectors.remove(sector);
    }

    List<T> in(Sector sector) {
        return sectors.getOrDefault(sector, Collections.emptyList());
    }

    /** Everything within this distance and some of what is a little further away. */
    void around(double x, double z, double distance, Consumer<T> task) {
        for (int sx = Sector.index(x - distance); sx <= Sector.index(x + distance); sx++) {
            for (int sz = Sector.index(z - distance); sz <= Sector.index(z + distance); sz++) {
                in(new Sector(sx, sz)).forEach(task);
            }
        }
    }

    /** Everything in this sector and in those around it. */
    void around(Sector middle, int sectorsAround, Consumer<T> task) {
        for (int dx = -sectorsAround; dx <= sectorsAround; dx++) {
            for (int dz = -sectorsAround; dz <= sectorsAround; dz++) {
                in(new Sector(middle.x + dx, middle.z + dz)).forEach(task);
            }
        }
    }

    Iterable<Map.Entry<Sector, List<T>>> sectors() {
        return sectors.entrySet();
    }
}
