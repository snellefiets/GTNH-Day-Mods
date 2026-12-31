package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.List;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.tree.CrownRoute;

/** Moves along a computed line, leg by leg: up a trunk, through leaves, across a gap. No physics are involved. */
abstract class RailStep extends Step {

    static final double CLIMB_SPEED = 0.12;
    static final double HURRIED_SPEED = 0.2;
    static final double CROWN_SPEED = 0.15;

    private static final int BURST_TICKS = 12;
    private static final int RUSTLE_TICKS = 7;

    /** One straight or curved line to a point. */
    static final class Leg {

        final double x;
        final double y;
        final double z;
        final double speed;
        final Pose pose;
        /** From the lane to the trunk, both 0 away from it. */
        int trunkX;
        int trunkZ;
        /** Climbs like real squirrels do: a short burst, a short stop. */
        boolean bursts;
        /** Height of the curve above the straight line. */
        double arc;
        /** Stays this long before it moves. */
        int wait;
        boolean leaves;

        Leg(double x, double y, double z, double speed, Pose pose) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.speed = speed;
            this.pose = pose;
        }
    }

    final List<Leg> legs = new ArrayList<>();
    private boolean planned;
    private Leg leg;
    private double fromX;
    private double fromY;
    private double fromZ;
    private double length;
    private double done;
    private int waited;
    private int burst;
    private int untilRustle;

    RailStep(SquirrelMind mind) {
        super(mind);
    }

    /** Fills {@link #legs}. @return false if there is no way */
    abstract boolean plan();

    /** Is there still something to hold on to? */
    boolean stillHolds() {
        return mind.grip.stillHolds();
    }

    /** At the end of the last leg. */
    abstract Result arrive();

    @Override
    void start() {
        planned = plan();
        if (planned && !legs.isEmpty()) next();
    }

    private void next() {
        leg = legs.remove(0);
        fromX = animal.posX;
        fromY = animal.posY;
        fromZ = animal.posZ;
        double x = leg.x - fromX;
        double y = leg.y - fromY;
        double z = leg.z - fromZ;
        length = Math.sqrt(x * x + y * y + z * z);
        done = 0;
        waited = leg.wait;
        animal.attach(leg.trunkX, leg.trunkZ);
        animal.setPose(waited > 0 ? Pose.SIT : leg.pose);
        if (leg.pose.climbing()) {
            animal.rotationYaw = animal.yawToTrunk();
        } else if (Math.abs(x) + Math.abs(z) > 0.05) {
            animal.rotationYaw = EntitySquirrel.yaw(x, z);
        }
        animal.rotationPitch = 0;
    }

    @Override
    Result tick() {
        if (!planned) return Result.FAILED;
        if (leg == null) return arrive();
        if (waited > 0) {
            if (--waited == 0) animal.setPose(leg.pose);
            return Result.RUNNING;
        }
        if (animal.ticksExisted % 10 == 0 && leg.arc == 0 && !stillHolds()) return Result.FAILED;
        if (leg.bursts && ++burst > BURST_TICKS) {
            burst = -6 - mind.random()
                .nextInt(9);
            return Result.RUNNING;
        }
        if (leg.bursts && burst < 0) return Result.RUNNING;
        if (--untilRustle < 0 && (leg.pose.climbing() || leg.leaves)) {
            untilRustle = RUSTLE_TICKS;
            Rustling.around(animal);
        }
        done = Math.min(length, done + leg.speed);
        double t = length < 1e-6 ? 1 : done / length;
        double height = fromY + (leg.y - fromY) * t + 4 * leg.arc * t * (1 - t);
        if (leg.arc > 0) {
            animal.rotationPitch = (float) Math.toDegrees(-Math.atan2(height - animal.posY, leg.speed));
        }
        animal.setPosition(fromX + (leg.x - fromX) * t, height, fromZ + (leg.z - fromZ) * t);
        if (t < 1) return Result.RUNNING;
        if (!legs.isEmpty()) {
            next();
            return Result.RUNNING;
        }
        leg = null;
        animal.rotationPitch = 0;
        return arrive();
    }

    /** Nobody stops in mid-air, and halfway into a crown it is faster to go on. */
    @Override
    boolean canStop() {
        return leg == null || leg.pose.climbing();
    }

    Leg leaf(double x, double y, double z) {
        Leg leg = new Leg(x, y, z, CROWN_SPEED, Pose.RUN);
        leg.leaves = true;
        legs.add(leg);
        return leg;
    }

    void leap(double x, double y, double z, double distance) {
        int ticks = (int) Math.max(8, Math.min(14, 5 + distance * 2));
        Leg leg = new Leg(x, y, z, distance / ticks, Pose.LEAP);
        leg.arc = CrownRoute.LEAP_HEIGHT;
        leg.wait = 8;
        legs.add(leg);
    }
}
