package com.snellefiets.daycreatures.ground;

import java.util.Random;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.BlockLook;

/** Listens where the mouse is, leaps up high and dives into the grass. */
final class PounceAct extends Act {

    private static final int LEAST_LISTENING = 20;
    private static final int MOST_LISTENING = 50;
    private static final int LEAP_TICKS = 13;
    // In blocks
    private static final double FURTHEST = 5;
    private static final double HIGH = 1.5;
    private static final double LOW = 0.5;
    /** It only hears where the mouse is. */
    private static final double MISJUDGES = 0.55;

    private final Hunt hunt;
    private int listening;
    private int ticks;
    private double height;
    private double[] start;
    private double[] goal;

    PounceAct(EntityFox fox) {
        super(fox);
        hunt = fox.hunt();
        listening = LEAST_LISTENING + fox.dice()
            .nextInt(MOST_LISTENING - LEAST_LISTENING + 1);
    }

    @Override
    void start() {
        animal.getNavigation()
            .stop();
        animal.setPose(GroundPose.LISTEN);
    }

    @Override
    Result tick() {
        if (goal == null) return listen();
        double done = (double) ++ticks / LEAP_TICKS;
        animal.setPos(
            start[0] + (goal[0] - start[0]) * done,
            start[1] + (goal[1] - start[1]) * done + height * 4 * done * (1 - done),
            start[2] + (goal[2] - start[2]) * done);
        if (ticks < LEAP_TICKS) return Result.RUNNING;
        animal.setPose(GroundPose.STAND);
        return hunt.snap() ? Result.DONE : fail();
    }

    private Result listen() {
        if (hunt.isLost() || hunt.distance() > FURTHEST) return fail();
        animal.getLookControl()
            .setLookAt(hunt.prey(), 20, 40);
        if (--listening > 0) return Result.RUNNING;
        return leap() ? Result.RUNNING : fail();
    }

    private boolean leap() {
        Random random = animal.dice();
        double x = hunt.prey()
            .getX() + random.nextGaussian() * MISJUDGES;
        double z = hunt.prey()
            .getZ() + random.nextGaussian() * MISJUDGES;
        double y = hunt.prey()
            .getY();
        if (!isFree(x, y, z) || !isFree(x, y + 1, z) || leadsIntoAHole(x, y, z)) return false;
        start = new double[] { animal.getX(), animal.getY(), animal.getZ() };
        goal = new double[] { x, y, z };
        boolean isOpen = isFree(x, y + 2, z) && isFree(animal.getX(), animal.getY() + 2, animal.getZ());
        height = isOpen ? HIGH : LOW;
        animal.setPose(GroundPose.POUNCE);
        animal.turnTo(x - animal.getX(), z - animal.getZ());
        return true;
    }

    /** Its prey may sit in there, or on the edge. */
    private boolean leadsIntoAHole(double x, double y, double z) {
        for (double floor = animal.getY() - animal.manners.deepestStep - 1; floor < y; floor++) {
            if (!isFree(x, floor, z)) return false;
        }
        return true;
    }

    private boolean isFree(double x, double y, double z) {
        BlockLook look = Wildlife.of(animal.level()).look;
        return look.kind((int) Math.floor(x), (int) Math.floor(y + 0.1), (int) Math.floor(z))
            .passable();
    }

    private Result fail() {
        hunt.missed();
        return Result.FAILED;
    }

    @Override
    boolean canStop() {
        return goal == null;
    }
}
