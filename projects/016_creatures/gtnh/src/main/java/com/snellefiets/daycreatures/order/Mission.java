package com.snellefiets.daycreatures.order;

import net.minecraft.entity.Entity;

/** The one order an animal is carrying out. Reports how it ends. */
public final class Mission {

    private final Entity animal;
    private Order order;
    private int end;

    public Mission(Entity animal) {
        this.animal = animal;
    }

    /** The one before is forgotten. */
    public void begin(Order next) {
        order = next;
        end = animal.ticksExisted + next.ticks;
    }

    /** {@code null} if there is none. */
    public Order order() {
        return order;
    }

    public boolean isLate() {
        return order != null && animal.ticksExisted >= end;
    }

    /** Nothing happens if there is no order. */
    public void done() {
        Order was = drop();
        if (was != null) Reports.tell(animal, CreatureEvents.ORDER_DONE, Reports.COMMAND, was.kind.command());
    }

    /** Nothing happens if there is no order. */
    public void fail(String why) {
        Order was = drop();
        if (was == null) return;
        Reports.tell(animal, CreatureEvents.ORDER_FAILED, Reports.COMMAND, was.kind.command(), Reports.WHY, why);
    }

    /** Forgets it, nobody is told. @return what it was */
    public Order drop() {
        Order was = order;
        order = null;
        return was;
    }
}
