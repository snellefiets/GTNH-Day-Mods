package com.snellefiets.daycreatures.order;

import net.minecraft.entity.Entity;

import com.snellefiets.daylib.api.control.Sight;

/** An animal that shows what it does, and that does what somebody tells it. */
public interface Steerable {

    /** For example "deer". */
    String kindName();

    /** What it does right now, in the words of {@link Order.Kind#doing} or its own. */
    String doing();

    /** Whom it is afraid of right now, {@code null} if there is nobody. */
    Entity threat();

    /** Adds what only its own kind has. */
    void describe(Sight sight);

    /**
     * Does this instead of what it wants. A new order replaces the old one.
     *
     * @throws IllegalArgumentException with the reason if it cannot
     */
    void follow(Order order);

    /** From now on it does what it wants again. */
    void stop();
}
