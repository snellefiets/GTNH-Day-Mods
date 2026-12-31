package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import net.minecraft.nbt.CompoundTag;

import com.snellefiets.daycreatures.tree.Tree;

/** The last few trees a squirrel was in, the newest at the end. */
final class TreeMemory {

    private static final int MOST = 5;
    private static final String TREES = "Trees";

    private final Deque<int[]> trees = new ArrayDeque<>();

    void add(Tree tree) {
        trees.removeIf(remembered -> is(remembered, tree));
        trees.add(new int[] { tree.x, tree.y, tree.z });
        if (trees.size() > MOST) trees.remove();
    }

    private static boolean is(int[] remembered, Tree tree) {
        return Math.abs(remembered[0] - tree.x) <= 1 && Math.abs(remembered[2] - tree.z) <= 1;
    }

    boolean knows(Tree tree) {
        for (int[] remembered : trees) if (is(remembered, tree)) return true;
        return false;
    }

    /** The one it was in the longest time ago, {@code null} if it knows none of them. */
    Tree oldestOf(List<Tree> candidates) {
        for (int[] remembered : trees) for (Tree tree : candidates) if (is(remembered, tree)) return tree;
        return null;
    }

    /** {@code null} if it has not been in a tree yet. */
    int[] last() {
        return trees.peekLast();
    }

    void write(CompoundTag tag) {
        int[] flat = new int[trees.size() * 3];
        int i = 0;
        for (int[] remembered : trees) for (int value : remembered) flat[i++] = value;
        tag.putIntArray(TREES, flat);
    }

    void read(CompoundTag tag) {
        int[] flat = tag.getIntArray(TREES)
            .orElse(new int[0]);
        trees.clear();
        for (int i = 0; i + 2 < flat.length; i += 3) trees.add(new int[] { flat[i], flat[i + 1], flat[i + 2] });
    }
}
