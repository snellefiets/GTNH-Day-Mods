package com.snellefiets.daycreatures.life;

import com.snellefiets.daycreatures.mind.Weights;

/** Eating and getting hungry. */
final class Meals {

    /** More than this part of what is there nobody finds in one round. */
    private static final float FOUND = 0.3F;
    /** So much hungrier it is after a round without a meal. */
    private static final float HUNGER = 0.25F;
    /** Each of its young costs an animal this much. */
    private static final float BIRTH = 0.12F;

    private Meals() {}

    static void grow(Habitat habitat) {
        for (Food food : Food.values()) habitat.setLevel(food, food.grown(habitat.level(food)));
    }

    /** One round. Where nobody knows what grows it finds just enough. */
    static void eat(Individual one) {
        if (one.named || one.habitat == null) return;
        Food food = one.species.habits.food;
        float meal = one.species.habits.meal;
        float capacity = one.habitat.capacity(food);
        float got = capacity <= 0 ? 0 : Math.min(meal, one.habitat.supply(food) * FOUND);
        if (got > 0) one.habitat.setLevel(food, one.habitat.level(food) - got / capacity);
        one.vitals.fed = Math.max(0, Math.min(1, one.vitals.fed - HUNGER + got / meal * one.species.habits.fills));
    }

    /** It looks for a better place before it is too late. */
    static boolean isHungry(Individual one) {
        if (one.named || one.habitat == null) return false;
        return one.vitals.fed < Weights.HUNGRY || one.habitat.level(one.species.habits.food) < Weights.EATEN_UP;
    }

    /** Is it well fed itself, and is there enough left for more of them? Without the second they all starve at once. */
    static boolean allowsYoung(Individual one) {
        if (one.named || one.habitat == null) return true;
        return one.vitals.fed > Weights.WELL_FED && one.habitat.level(one.species.habits.food) >= Weights.PLENTY;
    }

    static void bear(Individual one, int litter) {
        one.bears(litter);
        if (!one.named) one.vitals.fed -= BIRTH * litter;
    }
}
