package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.tree.CrownRoute;
import com.snellefiets.daycreatures.tree.Lane;
import com.snellefiets.daycreatures.tree.Tree;

/** From one crown into the next, through leaves and over gaps. */
final class CrownStep extends RailStep {

    private static final int STEPS_PER_PAUSE = 6;
    private static final int SHORTEST_PAUSE = 10;

    private final Tree tree;
    private final Lane lane;
    private final List<CrownRoute.Spot> route;

    /** @param lane the one whose seat is at the end of the route */
    CrownStep(SquirrelMind mind, Tree tree, Lane lane, List<CrownRoute.Spot> route) {
        super(mind);
        this.tree = tree;
        this.lane = lane;
        this.route = route;
    }

    /** From here straight into the crown of this tree, {@code null} if that does not work. */
    static CrownStep into(SquirrelMind mind, Tree next) {
        int x = (int) Math.floor(mind.animal.getX());
        int y = (int) Math.floor(mind.animal.getY() + 0.1);
        int z = (int) Math.floor(mind.animal.getZ());
        List<Lane> lanes = new ArrayList<>();
        for (Lane lane : next.lanes) if (lane.reachesCrown) lanes.add(lane);
        lanes.sort((a, b) -> Integer.compare(squared(a, x, z), squared(b, x, z)));
        for (Lane lane : lanes.subList(0, Math.min(2, lanes.size()))) {
            List<CrownRoute.Spot> route = CrownRoute
                .find(mind.wildlife().look, x, y, z, lane.seatX, lane.seatY, lane.seatZ);
            if (route != null) return new CrownStep(mind, next, lane, route);
        }
        return null;
    }

    private static int squared(Lane lane, int x, int z) {
        return (lane.seatX - x) * (lane.seatX - x) + (lane.seatZ - z) * (lane.seatZ - z);
    }

    @Override
    boolean plan() {
        double x = animal.getX();
        double z = animal.getZ();
        for (CrownRoute.Spot spot : route) {
            double nextX = spot.x + 0.5;
            double nextZ = spot.z + 0.5;
            if (spot.leap) {
                leap(nextX, spot.y, nextZ, Math.sqrt((nextX - x) * (nextX - x) + (nextZ - z) * (nextZ - z)));
            } else {
                Leg leg = leaf(nextX, spot.y, nextZ);
                leg.wait = pause();
            }
            x = nextX;
            z = nextZ;
        }
        return true;
    }

    /** Now and then it looks around, in ticks. */
    private int pause() {
        Random random = mind.random();
        return random.nextInt(STEPS_PER_PAUSE) == 0 ? SHORTEST_PAUSE + random.nextInt(SHORTEST_PAUSE * 2) : 0;
    }

    @Override
    Result arrive() {
        mind.holdCrown(tree, lane);
        return Result.DONE;
    }
}
