package com.snellefiets.daydiningtable.food;

import java.util.Comparator;

/** How often does the table serve the same food in a row? The names are part of every saved world. */
public enum Rotation {

    ONE_OF_EACH(Comparator.comparing((Dish d) -> d.familiarity, Familiarity.RAREST_FIRST)),
    REPEAT_EACH(Comparator.comparing((Dish d) -> !d.hasFullEffect())
        .thenComparing(d -> !(d.hasFullEffect() && d.wasJustEaten())));

    final Comparator<Dish> order;

    Rotation(Comparator<Dish> order) {
        this.order = order;
    }
}
