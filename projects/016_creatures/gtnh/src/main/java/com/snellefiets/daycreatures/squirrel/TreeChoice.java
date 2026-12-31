package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import com.snellefiets.daycreatures.tree.Tree;

/** Which of several trees suits best. Knows nothing but where they are. */
final class TreeChoice {

    // In blocks
    /** A tree closer to the danger than this is worse by as much as is missing. */
    private static final double SAFE = 10;
    /** So much further it runs for a tree that hides it. */
    private static final double WITHOUT_CROWN = 6;
    private static final double AVOIDED = 40;
    private static final double SCATTER = 4;
    /** It does not run past half the wood. */
    private static final int CLOSEST = 5;

    private TreeChoice() {}

    /**
     * Where to when somebody is after it. Better a little further than past the danger.
     *
     * @param here   x and z
     * @param danger x and z
     * @return {@code null} if there is none
     */
    static Tree refuge(List<Tree> trees, double[] here, double[] danger, Predicate<Tree> isAvoided) {
        Tree refuge = null;
        double shortest = Double.MAX_VALUE;
        for (Tree tree : trees) {
            double way = tree.distance(here[0], here[1]) + Math.max(0, SAFE - tree.distance(danger[0], danger[1]));
            if (!tree.reachesCrown()) way += WITHOUT_CROWN;
            if (isAvoided.test(tree)) way += AVOIDED;
            if (way >= shortest) continue;
            shortest = way;
            refuge = tree;
        }
        return refuge;
    }

    /**
     * One of the closest crowns to rest in.
     *
     * @param extra how much further away a tree counts, in blocks, because others live there
     * @return {@code null} if there is none
     */
    static Tree crown(List<Tree> trees, double[] here, Random random, ToDoubleFunction<Tree> extra) {
        Tree crown = null;
        double shortest = Double.MAX_VALUE;
        for (Tree tree : trees) {
            double way = tree.distance(here[0], here[1]) + random.nextDouble() * SCATTER + extra.applyAsDouble(tree);
            if (!tree.reachesCrown() || way >= shortest) continue;
            shortest = way;
            crown = tree;
        }
        return crown;
    }

    /** @return {@code null} if there is none */
    static Tree nearest(List<Tree> trees, double[] to) {
        Tree nearest = null;
        double shortest = Double.MAX_VALUE;
        for (Tree tree : trees) {
            double way = tree.distance(to[0], to[1]);
            if (way >= shortest) continue;
            shortest = way;
            nearest = tree;
        }
        return nearest;
    }

    /** Those it has not been in lately, the closest one first. */
    static List<Tree> fresh(List<Tree> trees, TreeMemory known, double[] here) {
        List<Tree> fresh = new ArrayList<>(trees);
        fresh.removeIf(known::knows);
        fresh.sort((a, b) -> Double.compare(a.distance(here[0], here[1]), b.distance(here[0], here[1])));
        return fresh;
    }

    /** @param trees the closest one first */
    static Tree oneOfTheClosest(List<Tree> trees, Random random) {
        return trees.get(random.nextInt(Math.min(CLOSEST, trees.size())));
    }
}
