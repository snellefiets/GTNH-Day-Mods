package com.snellefiets.daycreatures.bird;

import net.minecraft.util.MathHelper;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.seat.Seat;

/** Carries one bird from place to place. */
final class Flight {

    /** Part of its normal pace, at the start and at the end. */
    private static final double SLOWEST = 0.35;
    /** So many blocks it takes to get up to speed and to slow down again. */
    private static final double SPEEDS_UP = 2;
    private static final double SLOWS_DOWN = 3;
    private static final double HURRY = 1.3;
    private static final double STEEPEST = 60;
    /** It looks in the direction of the point this far ahead, in blocks. */
    private static final double NOSE = 0.4;
    /** It flies away this far and this high above the ground, in blocks. */
    private static final int AWAY = 200;
    private static final int HIGH_UP = 25;

    private final EntityWinged bird;
    private final Aviary aviary;
    private FlightPath path;
    private Seat goal;
    private double gone;
    /** How far it had come before it turned off, so that it does not slow down for that. */
    private double run;
    private boolean hurries;

    Flight(EntityWinged bird, Aviary aviary) {
        this.bird = bird;
        this.aviary = aviary;
    }

    /** @return whether there is a way */
    boolean start(Seat seat) {
        return start(new double[] { seat.x, seat.y, seat.z }, seat);
    }

    /**
     * Into the sky, where it ends without a place to sit.
     *
     * @param heading x and z of one block in this direction
     * @return whether there is a way
     */
    boolean startAway(double[] heading) {
        int top = aviary.look.top(MathHelper.floor_double(bird.posX), MathHelper.floor_double(bird.posZ));
        double[] sky = { bird.posX + heading[0] * AWAY, Math.max(bird.posY, top + HIGH_UP),
            bird.posZ + heading[1] * AWAY };
        return start(sky, null);
    }

    /** @param seat where it lands there, {@code null} for nowhere */
    boolean start(double[] point, Seat seat) {
        double[] from = { bird.posX, bird.posY, bird.posZ };
        FlightPath found = FlightPlanner.plan(aviary.look, bird.kind, from, point);
        if (found == null) return false;
        path = found;
        goal = found.isCut() ? null : seat;
        gone = 0;
        run = 0;
        hurries = false;
        return true;
    }

    /** Whom it is after has moved. If there is no way to there, it goes on to where it wanted to. */
    void turnTo(double[] point) {
        double before = run + gone;
        boolean hurried = hurries;
        if (!start(point, null)) return;
        run = before;
        hurries = hurried;
    }

    /** Faster than usual, until it lands. */
    void hurry() {
        hurries = true;
    }

    boolean isHurried() {
        return path != null && hurries;
    }

    boolean isUnderWay() {
        return path != null;
    }

    /** Where it will land, {@code null} if it is just flying away. */
    Seat goal() {
        return goal;
    }

    boolean isBlocked() {
        return path.isBlocked(aviary.look, gone, bird.kind.width / 2);
    }

    /** Stays in the air where it is. */
    void stop() {
        path = null;
        goal = null;
    }

    /** One tick further. @return whether it is there */
    boolean move() {
        double left = path.length() - gone;
        double part = Math
            .min(1, Math.min((run + gone + SPEEDS_UP / 4) / SPEEDS_UP, (left + SLOWS_DOWN / 6) / SLOWS_DOWN));
        gone += bird.kind.pace * Math.max(SLOWEST, part) * (hurries ? HURRY : 1);
        double[] at = path.at(gone);
        double[] ahead = path.at(gone + NOSE);
        look(ahead[0] - at[0], ahead[1] - at[1], ahead[2] - at[2]);
        bird.setPosition(at[0], at[1], at[2]);
        return gone >= path.length();
    }

    private void look(double x, double y, double z) {
        double flat = Math.hypot(x, z);
        if (flat > 0.05) bird.rotationYaw = EntitySmallAnimal.yaw(x, z);
        double pitch = flat + Math.abs(y) < 1e-3 ? 0 : -Math.toDegrees(Math.atan2(y, flat));
        bird.rotationPitch = (float) Math.max(-STEEPEST, Math.min(STEEPEST, pitch));
    }
}
