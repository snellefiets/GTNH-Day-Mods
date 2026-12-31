package com.snellefiets.daycreatures.ground;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.snellefiets.daycreatures.place.Shore;
import com.snellefiets.daycreatures.place.Walker.Gait;
import com.snellefiets.daycreatures.place.Waters;
import com.snellefiets.daycreatures.place.Waters.Way;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.swim.Buoyancy;
import com.snellefiets.daycreatures.tree.BlockLook;

/** Finds places in the water where an otter likes to be, and the way in and out. */
final class WaterSpots {

    private static final int TRIES = 12;
    /** In blocks per tick. */
    private static final double DIVES = 0.12;
    /** Who has not found any water does not look again so soon. */
    private static final int LOOKS_AGAIN_TICKS = 200;

    // In blocks
    private static final double NEAREST = 3;
    private static final double FURTHEST = 14;
    private static final int SEES_WATER = 20;
    private static final int SEES_LAND = 24;
    /** It sleeps this far from the bank. */
    private static final double BED = 2.5;
    /** From here it leaps ashore or into the water. */
    private static final double LEAP = 1.6;
    private static final double AT_THE_BANK = 0.7;
    private static final double CLOSE_ENOUGH = 2;

    private final EntityOtter otter;
    private final Range range;
    private final BlockLook look;
    private final Waters waters;
    private int looksAgain;

    WaterSpots(EntityOtter otter) {
        this.otter = otter;
        range = otter.mind()
            .range();
        look = Wildlife.of(otter.worldObj).look;
        waters = Wildlife.of(otter.worldObj).waters;
    }

    /** Somewhere at home in this water, as x and z, {@code null} if there is hardly any room. */
    double[] somewhere(Way way) {
        Random random = otter.getRNG();
        double[] from = otter.swimmer()
            .here();
        double[] outside = null;
        for (int i = 0; i < TRIES; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double open = waters.open(from, angle, FURTHEST, way);
            if (open < NEAREST) continue;
            // Under water only the end is sure to have air above it
            double distance = way == Way.SURFACE ? NEAREST + random.nextDouble() * (open - NEAREST) : open;
            double[] spot = { from[0] + Math.cos(angle) * distance, from[2] + Math.sin(angle) * distance };
            if (range.contains(spot[0], spot[1])) return spot;
            outside = spot;
        }
        return outside;
    }

    /** Down to the ground for a fish, and up again somewhere else. */
    Act dive() {
        return new DiveAct(otter, () -> somewhere(Way.UNDER_WATER), DIVES);
    }

    /** Can it swim there and breathe? */
    boolean isOpen(double x, double z) {
        double surface = waters.onTop(x, z);
        return waters.isSwimmable(x, surface, z) && waters.hasAir(x, surface, z);
    }

    /** Close to the bank, as x and z, {@code null} to stay right here. */
    double[] bed() {
        double[] from = otter.swimmer()
            .here();
        double[] land = shore();
        if (land == null) return null;
        double distance = Math.hypot(land[0] - from[0], land[2] - from[2]);
        if (distance <= BED) return null;
        double part = 1 - BED / distance;
        double[] bed = { from[0] + (land[0] - from[0]) * part, from[2] + (land[2] - from[2]) * part };
        double angle = Math.atan2(land[2] - from[2], land[0] - from[0]);
        double open = waters.open(from, angle, distance - BED, Way.SURFACE);
        return open + 1 < distance - BED ? null : bed;
    }

    private double[] shore() {
        double[] feet = { otter.posX, otter.swimmer()
            .surface(), otter.posZ };
        return Shore.nearest(look, feet, SEES_LAND);
    }

    /** Out of the water, nothing if there is no bank. */
    List<Act> ashore(double speed) {
        double[] land = shore();
        return land == null ? Collections.emptyList() : ashore(land, speed);
    }

    /** @param land x, y and z for its feet */
    List<Act> ashore(double[] land, double speed) {
        double[] to = { land[0], land[2] };
        return Arrays.asList(
            new SwimAct(otter, () -> to, GroundPose.SWIM, speed).stopAt(LEAP),
            LeapAct.overTheBank(otter, land));
    }

    /** From land into the closest water, nothing if there is none. */
    List<Act> intoWater(double speed) {
        double[] water = closest();
        return water == null ? Collections.emptyList() : intoWater(water, speed);
    }

    /** The same for one that flees: only if nothing is in its way, such as a fence. */
    List<Act> refuge(double speed) {
        double[] water = closest();
        return water == null || !isStraight(water) ? Collections.emptyList() : intoWater(water, speed);
    }

    /** As x, the surface and z, {@code null} if there is none. */
    private double[] closest() {
        if (otter.ticksExisted < looksAgain) return null;
        double[] water = waters.nearest(feet(), SEES_WATER);
        if (water == null) looksAgain = otter.ticksExisted + LOOKS_AGAIN_TICKS;
        return water;
    }

    private double[] feet() {
        return new double[] { otter.posX, otter.posY, otter.posZ };
    }

    private boolean isStraight(double[] water) {
        double[] feet = feet();
        double[] bank = waters.bank(feet, water);
        double x = bank[0] - feet[0];
        double z = bank[1] - feet[2];
        int blocks = (int) Math.hypot(x, z);
        boolean isFree = otter.room()
            .free(feet, Math.atan2(z, x), blocks) == blocks;
        return isFree && Shore.isReached(look, new double[] { bank[0], feet[1], bank[1] }, water);
    }

    /** @param water x, the surface and z */
    List<Act> intoWater(double[] water, double speed) {
        double[] bank = waters.bank(feet(), water);
        double[] goal = { water[0], water[1] - Buoyancy.DRAUGHT, water[2] };
        return Arrays.asList(
            new WalkAct(otter, bank, new Gait(speed, AT_THE_BANK, CLOSE_ENOUGH)),
            LeapAct.overTheBank(otter, goal));
    }
}
