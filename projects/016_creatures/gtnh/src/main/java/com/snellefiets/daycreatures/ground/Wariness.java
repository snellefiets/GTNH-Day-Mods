package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.mind.Weights;

/** How close a human or a hunter may come before an animal watches, ducks or runs. */
final class Wariness {

    /** The stronger one comes later. */
    enum Reaction {
        NONE,
        WATCH,
        DUCK,
        FLEE
    }

    /** A human who walks counts as they are. */
    private static final double RUNNING = 1.6;
    private static final double SNEAKING = 0.4;
    private static final double STANDING = 0.4;
    /** The boldest one lets a human come this much closer than the shyest one. */
    private static final double BOLDNESS = 0.3;
    /** And one that is starving this much closer than a full one. */
    private static final double HUNGER = 0.3;

    // In blocks
    double watches;
    double ducks;
    double flees;

    Wariness(double watches, double ducks, double flees) {
        this.watches = watches;
        this.ducks = ducks;
        this.flees = flees;
    }

    /** Nobody further away than this matters. */
    double range() {
        return Math.max(flees, Math.max(watches, ducks)) * RUNNING;
    }

    /**
     * @param distance in blocks
     * @param pace     how the human moves
     * @param courage  see {@link #courage}
     */
    Reaction to(double distance, Pace pace, double courage) {
        double felt = distance * courage / pace.scare;
        // Whoever stands still is not worth hiding from
        double flight = pace == Pace.STANDING ? flees * STANDING : flees;
        if (felt < flight) return Reaction.FLEE;
        if (felt < ducks && pace != Pace.STANDING) return Reaction.DUCK;
        return felt < watches ? Reaction.WATCH : Reaction.NONE;
    }

    /** 1 for a shy animal that is full, more for a bold or a hungry one. */
    static double courage(float boldness, float fed) {
        return (1 + BOLDNESS * boldness) * (1 + HUNGER * (1 - fed));
    }

    enum Pace {

        STANDING(1),
        SNEAKING(Wariness.SNEAKING),
        WALKING(1),
        RUNNING(Wariness.RUNNING);

        private final double scare;

        Pace(double scare) {
            this.scare = scare;
        }

        /** @param speed blocks per tick, no matter if on foot, riding or flying */
        static Pace of(double speed, boolean sprinting, boolean sneaking) {
            return sprinting ? RUNNING : of(speed, sneaking);
        }

        static Pace of(double speed, boolean sneaking) {
            if (speed > Weights.RUNNING_PACE) return RUNNING;
            if (sneaking) return SNEAKING;
            return speed > Weights.STANDING_PACE ? WALKING : STANDING;
        }
    }
}
