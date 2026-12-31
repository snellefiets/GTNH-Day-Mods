package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** Runs away in great leaps, the whole herd in the same direction. */
final class BoundAct extends Act {

    private static final int MOST_LEGS = 7;
    // In blocks
    private static final double CUT = 1.5;
    private static final double ANYWHERE = 100;
    /** It aims so far ahead while it is in the air. */
    private static final double AHEAD = 5;
    /** With less than that in front of it it rather runs. */
    private static final double ROOM = 5;
    /** One leap at full speed does not take it further. */
    private static final int LONGEST_LEAP = 6;
    /** From the ground to the next leap. */
    private static final int STEPS_TICKS = 4;

    private final Senses senses;
    private final Manners manners;
    private Walker leg;
    private double[] goal;
    private int legs;
    private int steps;

    BoundAct(EntityGroundAnimal animal, Senses senses) {
        super(animal);
        this.senses = senses;
        manners = animal.manners;
        steps = animal.dice()
            .nextInt(STEPS_TICKS + 1);
    }

    @Override
    double[] target() {
        return goal;
    }

    @Override
    Result tick() {
        if (leg == null) {
            if (isFarEnough()) {
                animal.setPose(GroundPose.STAND);
                return Result.DONE;
            }
            leg = nextLeg();
        }
        if (leg.tick() != Result.RUNNING) leg = null;
        if (animal.onGround()) {
            run();
        } else {
            fly();
        }
        return Result.RUNNING;
    }

    private boolean isFarEnough() {
        if (!animal.onGround() || legs < manners.fewestLegs) return false;
        return legs >= MOST_LEGS || senses.distanceToDanger() >= manners.safe;
    }

    private Walker nextLeg() {
        legs++;
        double angle = senses.wayOut();
        goal = new double[] { animal.getX() + Math.cos(angle) * manners.leg,
            animal.getZ() + Math.sin(angle) * manners.leg };
        return new Walker(animal, () -> goal, new Gait(manners.flees, CUT, ANYWHERE));
    }

    private void run() {
        animal.setPose(GroundPose.STAND);
        boolean isUnderWay = !animal.getNavigation()
            .isDone();
        if (!isUnderWay || Math.hypot(goal[0] - animal.getX(), goal[1] - animal.getZ()) < ROOM) return;
        if (++steps < STEPS_TICKS || leadsOverAnEdge()) return;
        steps = 0;
        animal.getJumpControl()
            .jump();
    }

    private boolean leadsOverAnEdge() {
        double[] feet = { animal.getX(), animal.getY(), animal.getZ() };
        double ahead = Math.toRadians(animal.getYRot() + 90);
        return animal.room()
            .hasDrop(feet, ahead, LONGEST_LEAP);
    }

    /** Straight on. Otherwise it would turn around to the point it is just flying over. */
    private void fly() {
        animal.setPose(GroundPose.BOUND);
        double yaw = Math.toRadians(animal.getYRot());
        animal.getMoveControl()
            .setWantedPosition(
                animal.getX() - Math.sin(yaw) * AHEAD,
                animal.getY(),
                animal.getZ() + Math.cos(yaw) * AHEAD,
                manners.flees);
    }
}
