package com.snellefiets.daywaterflows.sealing;

import java.util.Arrays;

import it.unimi.dsi.fastutil.ints.IntArrayList;

/**
 * The smallest cut in a network, calculated with Dinic's algorithm. Every spot may either be closed for its price, or
 * it fills up and then costs its loss. If there are several equally cheap cuts, the one closer to the source wins.
 */
final class MinimumCut {

    private static final int INFINITE = 1 << 30;

    /** The start of all paths and their end. After that come two nodes per spot: in and out. */
    private static final int SOURCE = 0;
    private static final int SINK = 1;

    /** Per node the edge recorded last, per edge the one before. */
    private final IntArrayList lastEdge = new IntArrayList();
    private final IntArrayList previousEdge = new IntArrayList();
    private final IntArrayList target = new IntArrayList();
    /** What still fits through an edge. To each belongs the one beside it, in the opposite direction. */
    private final IntArrayList free = new IntArrayList();

    private int[] layer = {};
    private int[] nextEdge = {};
    private int[] queue = {};

    void begin() {
        lastEdge.clear();
        previousEdge.clear();
        target.clear();
        free.clear();
        lastEdge.add(-1);
        lastEdge.add(-1);
    }

    /** One more spot. The first one has the number 0. */
    void add(int price) {
        lastEdge.add(-1);
        lastEdge.add(-1);
        int spot = lastEdge.size() / 2 - 2;
        edge(in(spot), out(spot), price);
    }

    /** This much stands here or comes from the lake. */
    void source(int spot, int steps) {
        edge(SOURCE, in(spot), steps);
    }

    void link(int from, int to) {
        edge(out(from), in(to), INFINITE);
    }

    /** If this spot fills up, it costs this much. */
    void loss(int spot, int steps) {
        edge(out(spot), SINK, steps);
    }

    private static int in(int spot) {
        return 2 + 2 * spot;
    }

    private static int out(int spot) {
        return 3 + 2 * spot;
    }

    private void edge(int from, int to, int room) {
        half(from, to, room);
        half(to, from, 0);
    }

    private void half(int from, int to, int room) {
        previousEdge.add(lastEdge.getInt(from));
        target.add(to);
        free.add(room);
        lastEdge.set(from, target.size() - 1);
    }

    /** @return what the cut costs. If it is at least {@code enough}, the calculation stops there */
    int calculate(int enough) {
        int nodes = lastEdge.size();
        if (layer.length < nodes) {
            layer = new int[nodes * 2];
            nextEdge = new int[nodes * 2];
            queue = new int[nodes * 2];
        }
        int sum = 0;
        while (sum < enough && buildLayers()) {
            for (int i = 0; i < nodes; i++) {
                nextEdge[i] = lastEdge.getInt(i);
            }
            int more = push();
            while (more > 0 && sum < enough) {
                sum += more;
                more = push();
            }
        }
        return sum;
    }

    /** Does this spot lie exactly on the cut after {@link #calculate}? */
    boolean isCut(int spot) {
        return layer[in(spot)] >= 0 && layer[out(spot)] < 0;
    }

    /** Counts from the source over how many edges every node is reachable. */
    private boolean buildLayers() {
        Arrays.fill(layer, 0, lastEdge.size(), -1);
        layer[SOURCE] = 0;
        queue[0] = SOURCE;
        int end = 1;
        for (int i = 0; i < end; i++) {
            int here = queue[i];
            for (int k = lastEdge.getInt(here); k >= 0; k = previousEdge.getInt(k)) {
                int there = target.getInt(k);
                if (free.getInt(k) > 0 && layer[there] < 0) {
                    layer[there] = layer[here] + 1;
                    queue[end++] = there;
                }
            }
        }
        return layer[SINK] >= 0;
    }

    /** Sends as much as possible over a single path. Without recursion, because paths can get long. */
    private int push() {
        int length = 0;
        int here = SOURCE;
        while (here != SINK) {
            int k = nextEdge[here];
            if (k < 0) {
                if (length == 0) {
                    return 0;
                }
                // Dead end, one step back and the next edge there
                int taken = queue[--length];
                here = target.getInt(taken ^ 1);
                nextEdge[here] = previousEdge.getInt(nextEdge[here]);
            } else if (free.getInt(k) > 0 && layer[target.getInt(k)] == layer[here] + 1) {
                queue[length++] = k;
                here = target.getInt(k);
            } else {
                nextEdge[here] = previousEdge.getInt(k);
            }
        }
        int amount = INFINITE;
        for (int i = 0; i < length; i++) {
            amount = Math.min(amount, free.getInt(queue[i]));
        }
        for (int i = 0; i < length; i++) {
            int k = queue[i];
            free.set(k, free.getInt(k) - amount);
            free.set(k ^ 1, free.getInt(k ^ 1) + amount);
        }
        return amount;
    }
}
