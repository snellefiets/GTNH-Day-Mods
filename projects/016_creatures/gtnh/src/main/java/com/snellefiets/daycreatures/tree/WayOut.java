package com.snellefiets.daycreatures.tree;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** From the foot of a trunk out of the low leaves around it, and never into the next trunk. */
public final class WayOut {

    private static final int FURTHEST = 4;

    private WayOut() {}

    /**
     * @return the columns on the way as x and z, starting with the lane itself and ending in the open. {@code null} if
     *         there is no way out.
     */
    public static List<int[]> find(BlockLook look, Lane lane) {
        // Straight away from the trunk first, then to both sides
        int[][] sides = { { -lane.toTrunkX, -lane.toTrunkZ }, { lane.toTrunkZ, lane.toTrunkX },
            { -lane.toTrunkZ, -lane.toTrunkX } };
        Map<int[], int[]> before = new HashMap<>();
        Set<Long> seen = new HashSet<>();
        Deque<int[]> open = new ArrayDeque<>();
        open.add(new int[] { lane.x, lane.z });
        seen.add(key(lane.x, lane.z));
        while (!open.isEmpty()) {
            int[] at = open.remove();
            Kind kind = look.kind(at[0], lane.bottom, at[1]);
            if (kind == Kind.FREE) return way(at, before);
            if (kind != Kind.LEAVES) continue;
            for (int[] side : sides) {
                int[] next = { at[0] + side[0], at[1] + side[1] };
                int far = Math.max(Math.abs(next[0] - lane.x), Math.abs(next[1] - lane.z));
                if (far > FURTHEST || !seen.add(key(next[0], next[1]))) continue;
                before.put(next, at);
                open.add(next);
            }
        }
        return null;
    }

    private static List<int[]> way(int[] end, Map<int[], int[]> before) {
        LinkedList<int[]> way = new LinkedList<>();
        for (int[] at = end; at != null; at = before.get(at)) way.addFirst(at);
        return Collections.unmodifiableList(way);
    }

    private static long key(int x, int z) {
        return (long) x << 32 | z & 0xFFFFFFFFL;
    }
}
