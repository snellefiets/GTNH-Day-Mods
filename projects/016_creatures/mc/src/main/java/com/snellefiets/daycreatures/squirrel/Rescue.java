package com.snellefiets.daycreatures.squirrel;

import net.minecraft.core.BlockPos;

import com.snellefiets.daycreatures.place.Footing;
import com.snellefiets.daycreatures.place.Pit;
import com.snellefiets.daycreatures.place.Shore;
import com.snellefiets.daycreatures.tree.BlockKinds;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;
import com.snellefiets.daycreatures.tree.Tree;
import com.snellefiets.daycreatures.tree.WorldLook;

/** Out of a place where a squirrel cannot stay. Whatever else it wants, this comes first. */
final class Rescue {

    // In blocks
    private static final int FURTHEST = 16;
    private static final int LEAP = 4;
    private static final int CROWN_RANGE = 6;
    /** This far above its feet is what is around them. */
    private static final double ABOVE = 0.1;

    private Rescue() {}

    /**
     * @param foundNoWay it just tried to get somewhere on foot, in vain
     * @return {@code null} if it is fine where it is, or if there is no way out
     */
    static Step find(SquirrelMind mind, boolean foundNoWay) {
        Step rescue = isSinking(mind) ? ashore(mind) : null;
        if (rescue == null) rescue = outOfTheLeaves(mind);
        boolean isStuck = foundNoWay || isSinking(mind);
        return rescue == null && isStuck ? outOfThePit(mind) : rescue;
    }

    private static Step outOfThePit(SquirrelMind mind) {
        double[] feet = feet(mind);
        Pit.Exit exit = Pit.exit(
            mind.wildlife().look,
            (int) Math.floor(feet[0]),
            (int) Math.floor(feet[1] + ABOVE),
            (int) Math.floor(feet[2]));
        return exit == null ? null : new ScrambleStep(mind, exit);
    }

    static boolean isSinking(SquirrelMind mind) {
        return isInLiquid(mind) || isInTheMud(mind);
    }

    static boolean isInLiquid(SquirrelMind mind) {
        return Footing.isInLiquid(mind.animal, mind.wildlife().look);
    }

    static boolean isInTheMud(SquirrelMind mind) {
        return Footing.isInTheMud(mind.animal, mind.wildlife().look);
    }

    /**
     * Close to the shore one leap is enough. Further out it swims, or leaps again and again where that is impossible.
     */
    private static Step ashore(SquirrelMind mind) {
        double[] feet = feet(mind);
        double[] shore = Shore.nearest(mind.wildlife().look, feet, FURTHEST);
        if (shore == null) return null;
        double part = LEAP / Math.hypot(shore[0] - feet[0], shore[2] - feet[2]);
        if (part >= 1) return new HopStep(mind, shore);
        if (canSwim(mind)) {
            return new WalkStep(mind, () -> new double[] { shore[0], shore[2] }, WalkStep.HURRY, 0.4, 100);
        }
        double x = feet[0] + (shore[0] - feet[0]) * part;
        double z = feet[2] + (shore[2] - feet[2]) * part;
        return new HopStep(mind, new double[] { x, shore[1], z });
    }

    /** In water. Many other liquids, for example oil, pull everybody down. */
    private static boolean canSwim(SquirrelMind mind) {
        double[] feet = feet(mind);
        return BlockKinds
            .isWater(WorldLook.blockAt(mind.animal.level(), BlockPos.containing(feet[0], feet[1] + ABOVE, feet[2])));
    }

    private static double[] feet(SquirrelMind mind) {
        return new double[] { mind.animal.getX(), mind.animal.getY(), mind.animal.getZ() };
    }

    /** In the leaves or on top of them without a trunk to climb down, for example after a tree was felled. */
    private static Step outOfTheLeaves(SquirrelMind mind) {
        BlockLook look = mind.wildlife().look;
        int x = (int) Math.floor(mind.animal.getX());
        int y = (int) Math.floor(mind.animal.getY() + 0.1);
        int z = (int) Math.floor(mind.animal.getZ());
        Kind below = look.kind(x, y - 1, z);
        if (below != Kind.LEAVES && below != Kind.WOOD && look.kind(x, y, z) != Kind.LEAVES) return null;
        for (Tree near : mind.wildlife().atlas.near(mind.animal.getX(), mind.animal.getZ(), CROWN_RANGE)) {
            Step cross = CrownStep.into(mind, near);
            if (cross != null) return cross;
        }
        return DropStep.find(mind);
    }
}
