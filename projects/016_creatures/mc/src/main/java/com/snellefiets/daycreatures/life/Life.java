package com.snellefiets.daycreatures.life;

import com.snellefiets.daycreatures.mind.Weights;

/** What an animal decides in one round, as long as nobody else has a say in it. */
final class Life {

    /** What it wants to do, before it is clear whether there is a place to go to. */
    enum Wish {
        STAY,
        /** It has seen enough of its home, or it is hungry. */
        WANDER,
        /** Somebody else was here first, or this is no place for it. */
        LEAVE,
        DIE
    }

    private Life() {}

    /**
     * Its age and its hunger already include this round.
     *
     * @param taken    another one that was here first lives too close
     * @param hasYoung one of its young is not grown up yet
     */
    static Wish wish(Individual one, boolean taken, boolean hasYoung) {
        Vitals vitals = one.vitals;
        if (one.named) return Wish.STAY;
        if (vitals.age > vitals.lifespan || vitals.fed <= 0) return Wish.DIE;
        if (!one.isAdult()) return Wish.STAY;
        if (taken || isBare(one)) return Wish.LEAVE;
        vitals.crowded = 0;
        vitals.stays--;
        if (Meals.isHungry(one)) return Wish.WANDER;
        return vitals.stays > 0 || hasYoung ? Wish.STAY : Wish.WANDER;
    }

    private static boolean isBare(Individual one) {
        Habits habits = one.species.habits;
        // For whoever lives in the water grass is as good as trees
        if (habits.trees > 0 && habits.water == 0) return one.vitals.trees < habits.trees;
        return one.habitat != null && one.habitat.isBare(one.species);
    }

    /** There is no other place for it. */
    static Decision withoutPlace(Vitals one, Wish wish) {
        boolean hasToGo = wish == Wish.LEAVE;
        return hasToGo && ++one.crowded >= Weights.TRIES ? Decision.DIE : Decision.STAY;
    }
}
