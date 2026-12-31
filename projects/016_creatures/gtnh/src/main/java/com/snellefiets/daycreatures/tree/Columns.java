package com.snellefiets.daycreatures.tree;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Columns of blocks around the one an animal is in. */
public final class Columns {

    private Columns() {}

    /** @return how far each of them is away as x and z, the closest ones first and the one in the middle too */
    public static List<int[]> around(int reach) {
        List<int[]> columns = new ArrayList<>();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) columns.add(new int[] { dx, dz });
        }
        columns.sort(Comparator.comparingInt(Columns::ring));
        return columns;
    }

    /** 0 for the one in the middle, 1 for the eight around it, and so on. */
    public static int ring(int[] column) {
        return Math.max(Math.abs(column[0]), Math.abs(column[1]));
    }
}
