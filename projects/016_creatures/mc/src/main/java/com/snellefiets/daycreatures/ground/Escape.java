package com.snellefiets.daycreatures.ground;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.snellefiets.daycreatures.place.Footing;
import com.snellefiets.daycreatures.place.Pit;
import com.snellefiets.daycreatures.place.Shore;
import com.snellefiets.daycreatures.place.Walker.Gait;
import com.snellefiets.daycreatures.tree.BlockLook;

/** Out of a place where no animal can stay: water, mud or a pit. */
final class Escape {

    // In blocks
    private static final int FURTHEST = 16;
    private static final double LEAP = 3;
    private static final double AT_THE_WALL = 0.35;
    private static final double SWUM_ASHORE = 0.5;
    private static final double ANYWHERE = 100;

    private Escape() {}

    static boolean isSinking(EntityGroundAnimal animal, BlockLook look) {
        if (animal.swims()) return false;
        return Footing.isInLiquid(animal, look) || Footing.isInTheMud(animal, look);
    }

    /**
     * @param foundNoWay it just tried to get somewhere on foot, in vain
     * @return what to do, nothing if it is fine where it is or if there is no way out
     */
    static List<Act> find(EntityGroundAnimal animal, BlockLook look, boolean foundNoWay) {
        if (animal.swims()) return Collections.emptyList();
        if (!isSinking(animal, look)) return foundNoWay ? outOfThePit(animal, look) : Collections.emptyList();
        List<Act> ashore = ashore(animal, look);
        return ashore.isEmpty() ? outOfThePit(animal, look) : ashore;
    }

    private static List<Act> ashore(EntityGroundAnimal animal, BlockLook look) {
        double[] feet = { animal.getX(), animal.getY(), animal.getZ() };
        double[] shore = Shore.nearest(look, feet, FURTHEST);
        if (shore == null) return Collections.emptyList();
        double part = LEAP / Math.hypot(shore[0] - feet[0], shore[2] - feet[2]);
        if (part >= 1) return Collections.singletonList(LeapAct.to(animal, shore));
        if (animal.isInWater()) {
            double[] to = { shore[0], shore[2] };
            return Collections
                .singletonList(new WalkAct(animal, to, new Gait(animal.manners.flees, SWUM_ASHORE, ANYWHERE)));
        }
        double[] closer = { feet[0] + (shore[0] - feet[0]) * part, shore[1], feet[2] + (shore[2] - feet[2]) * part };
        return Collections.singletonList(LeapAct.to(animal, closer));
    }

    private static List<Act> outOfThePit(EntityGroundAnimal animal, BlockLook look) {
        Pit.Exit exit = Pit.exit(
            look,
            (int) Math.floor(animal.getX()),
            (int) Math.floor(animal.getY() + 0.1),
            (int) Math.floor(animal.getZ()));
        if (exit == null) return Collections.emptyList();
        if (isSinking(animal, look)) return Collections.singletonList(LeapAct.swimmingOutOf(animal, exit));
        int[] foot = exit.way.get(exit.way.size() - 1);
        Gait gait = new Gait(animal.manners.travels, AT_THE_WALL, 1);
        return Arrays.asList(
            new WalkAct(animal, new double[] { foot[0] + 0.5, foot[2] + 0.5 }, gait),
            LeapAct.outOf(animal, exit));
    }
}
