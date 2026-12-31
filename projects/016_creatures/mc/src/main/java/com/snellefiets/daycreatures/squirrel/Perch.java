package com.snellefiets.daycreatures.squirrel;

import com.snellefiets.daycreatures.tree.Lane;
import com.snellefiets.daycreatures.tree.Tree;
import com.snellefiets.daycreatures.tree.TreeReader;

/** The place in a tree where a squirrel was when the world was saved. */
final class Perch {

    private static final boolean IN_CROWN = true;
    private static final boolean ON_BARK = false;
    private static final double SAME_HEIGHT = 0.6;
    private static final double SAME_SEAT_SQUARED = 0.3;
    private static final double SAME_BARK_SQUARED = 0.05;

    final Tree tree;
    final Lane lane;
    final boolean inCrown;

    private Perch(Tree tree, Lane lane, boolean inCrown) {
        this.tree = tree;
        this.lane = lane;
        this.inCrown = inCrown;
    }

    /** @return {@code null} if the tree is gone or the animal is somewhere else by now */
    static Perch find(SquirrelMind mind, int[] lastTree) {
        Tree tree = TreeReader.from(mind.wildlife().look, lastTree[0], lastTree[1], lastTree[2]);
        if (tree == null) return null;
        for (Lane lane : tree.lanes) if (isOnSeat(mind.animal, lane)) return new Perch(tree, lane, IN_CROWN);
        for (Lane lane : tree.lanes) if (isOnBark(mind.animal, lane)) return new Perch(tree, lane, ON_BARK);
        return null;
    }

    private static boolean isOnSeat(EntitySquirrel animal, Lane lane) {
        double x = lane.seatX + 0.5 - animal.getX();
        double z = lane.seatZ + 0.5 - animal.getZ();
        boolean sameHeight = Math.abs(lane.seatY - animal.getY()) < SAME_HEIGHT;
        return lane.reachesCrown && sameHeight && x * x + z * z < SAME_SEAT_SQUARED;
    }

    private static boolean isOnBark(EntitySquirrel animal, Lane lane) {
        double x = ClimbStep.barkX(lane, animal) - animal.getX();
        double z = ClimbStep.barkZ(lane, animal) - animal.getZ();
        boolean besideTrunk = animal.getY() >= lane.bottom - 0.1 && animal.getY() <= lane.top + 1.1;
        return besideTrunk && x * x + z * z <= SAME_BARK_SQUARED;
    }
}
