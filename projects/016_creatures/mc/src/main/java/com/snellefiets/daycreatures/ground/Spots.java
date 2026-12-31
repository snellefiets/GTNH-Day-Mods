package com.snellefiets.daycreatures.ground;

import java.util.Random;

import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** Finds places on the ground where an animal likes to be. */
final class Spots {

    private static final int TRIES = 16;
    /** That bad is a spot without cover for those who need it. */
    private static final double OPEN = 100;
    /** That bad is natural ground without grass, only good enough to get on from there. */
    private static final double BARE = 1000;
    /** Up or down, in blocks. */
    private static final int STEEPEST = 3;

    private final EntityGroundAnimal animal;
    private final Range range;
    private final BlockLook look;
    private final Company company;

    Spots(EntityGroundAnimal animal, Range range, Company company) {
        this.animal = animal;
        this.range = range;
        this.company = company;
        look = Wildlife.of(animal.level()).look;
    }

    /**
     * Somewhere at home, with grass on the ground if there is any. Those who need cover rather go where there is some,
     * and those who
     * live in herds to where the others are.
     *
     * @return x and z, {@code null} if there is no such place
     */
    double[] around(double nearest, double furthest) {
        company.look();
        double[] best = null;
        double worst = Double.MAX_VALUE;
        for (int i = 0; i < TRIES; i++) {
            double[] spot = random(nearest, furthest, 0, Math.PI);
            int feet = feet(spot);
            boolean isGood = feet >= BlockLook.BOTTOM && range.contains(spot[0], spot[1])
                && kind(spot, feet - 1) == Kind.SOIL;
            if (!isGood || company.isTaken(spot)) continue;
            double flaw = company.detour(spot) + flaw(spot, feet);
            if (flaw >= worst) continue;
            worst = flaw;
            best = spot;
            if (flaw == 0) break;
        }
        return best;
    }

    private double flaw(double[] spot, int feet) {
        boolean isGrass = look.isGrass((int) Math.floor(spot[0]), feet - 1, (int) Math.floor(spot[1]));
        double flaw = isGrass ? 0 : BARE;
        return animal.manners.needsCover && !isCover(spot, feet) ? flaw + OPEN : flaw;
    }

    private Kind kind(double[] spot, int y) {
        return look.kind((int) Math.floor(spot[0]), y, (int) Math.floor(spot[1]));
    }

    /**
     * The closest cover, no matter if at home, but not past the danger.
     *
     * @param away from the danger, as an angle
     * @return x and z, {@code null} if there is none
     */
    double[] cover(double away, double furthest) {
        double[] closest = null;
        double shortest = Double.MAX_VALUE;
        for (int i = 0; i < 2 * TRIES; i++) {
            double[] spot = random(1, furthest, away, Math.PI / 2);
            double distance = Math.hypot(spot[0] - animal.getX(), spot[1] - animal.getZ());
            int feet = distance < shortest ? feet(spot) : BlockLook.NOWHERE;
            if (feet < BlockLook.BOTTOM || !isCover(spot, feet)) continue;
            shortest = distance;
            closest = spot;
        }
        return closest;
    }

    /** @param spread to both sides of this angle */
    private double[] random(double nearest, double furthest, double angle, double spread) {
        Random random = animal.dice();
        double direction = angle + (random.nextDouble() * 2 - 1) * spread;
        double distance = nearest + random.nextDouble() * (furthest - nearest);
        return new double[] { Math.floor(animal.getX() + Math.cos(direction) * distance) + 0.5,
            Math.floor(animal.getZ() + Math.sin(direction) * distance) + 0.5 };
    }

    /** The height for its feet there, {@link BlockLook#NOWHERE} if it cannot stand there. */
    private int feet(double[] spot) {
        int feet = Shelter.surface(look, (int) Math.floor(spot[0]), (int) Math.floor(spot[1]));
        return Math.abs(feet - animal.getY()) > STEEPEST ? BlockLook.NOWHERE : feet;
    }

    private boolean isCover(double[] spot, int feet) {
        return Cover.isAt(animal.level(), (int) Math.floor(spot[0]), feet, (int) Math.floor(spot[1]));
    }
}
