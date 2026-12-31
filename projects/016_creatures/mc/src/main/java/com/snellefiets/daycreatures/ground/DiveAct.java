package com.snellefiets.daycreatures.ground;

import java.util.function.Supplier;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Waters;
import com.snellefiets.daycreatures.place.Waters.Way;
import com.snellefiets.daycreatures.swim.Buoyancy;
import com.snellefiets.daycreatures.swim.Dive;

/** Down to the ground, along it, and up again somewhere else where there is air. */
final class DiveAct extends WaterAct {

    // In blocks
    private static final double DEEPEST = 8;
    private static final double OFF_THE_GROUND = 0.1;
    private static final double LOOKS_FOR_AIR = 12;
    private static final double BELOW_THE_ICE = 0.6;
    private static final int DIRECTIONS = 16;
    /** Whoever has not found any air until then stays where it is. It does not drown. */
    private static final int GIVES_UP_TICKS = 400;

    private final Supplier<double[]> choice;
    private final double speed;
    private double[] target;
    /** {@code null} where the water is too shallow. */
    private Dive dive;
    private boolean looksForAir;
    private int ticks;

    /**
     * @param choice x and z, only asked when it sets out, {@code null} to dive where it is
     * @param speed  in blocks per tick
     */
    DiveAct(EntityOtter otter, Supplier<double[]> choice, double speed) {
        super(otter);
        this.choice = choice;
        this.speed = speed;
    }

    @Override
    void start() {
        super.start();
        if (!swimmer.isInWater()) return;
        target = choice.get();
        if (target == null) target = new double[] { animal.getX(), animal.getZ() };
        double distance = swimmer.distance(target);
        if (swimmer.depth() < Waters.DIVABLE && distance <= SwimAct.THERE) return;
        dive = Dive.over(distance, speed);
        animal.setPose(GroundPose.DIVE);
        swimmer.splash();
    }

    @Override
    Result swim() {
        if (dive == null || ++ticks > GIVES_UP_TICKS) return Result.DONE;
        if (!dive.isOver(ticks)) {
            swimmer.swim(target, speed, ground() * dive.depth(ticks));
            return Result.RUNNING;
        }
        return swimmer.hasAir() ? comeUp() : lookForAir();
    }

    /** Only the time counts, it may turn around at the ground. */
    @Override
    boolean getsSomewhere() {
        return dive != null && !dive.isOver(ticks) && swimmer.distance(target) > SwimAct.THERE;
    }

    /** From where its feet are at the surface down to the ground. */
    private double ground() {
        return Math.max(0, Math.min(DEEPEST, swimmer.depth() - Buoyancy.DRAUGHT - OFF_THE_GROUND));
    }

    private Result comeUp() {
        swimmer.swim(target, speed, 0);
        if (!swimmer.isAtSurface()) return Result.RUNNING;
        animal.setPose(GroundPose.SWIM);
        swimmer.drip();
        return Result.DONE;
    }

    private Result lookForAir() {
        if (!looksForAir) {
            looksForAir = true;
            double[] air = air();
            if (air == null) return Result.DONE;
            target = air;
        }
        if (swimmer.distance(target) <= SwimAct.THERE / 2) return Result.DONE;
        swimmer.swim(target, speed, Math.min(BELOW_THE_ICE, ground()));
        return Result.RUNNING;
    }

    private double[] air() {
        double[] here = swimmer.here();
        double closest = Double.MAX_VALUE;
        double[] air = null;
        for (int i = 0; i < DIRECTIONS; i++) {
            double angle = Math.PI * 2 * i / DIRECTIONS;
            double distance = swimmer.waters.open(here, angle, LOOKS_FOR_AIR, Way.TO_THE_NEXT_AIR);
            if (distance == 0 || distance >= closest) continue;
            closest = distance;
            air = new double[] { here[0] + Math.cos(angle) * distance, here[2] + Math.sin(angle) * distance };
        }
        return air;
    }

    @Override
    double[] target() {
        return target;
    }
}
