package com.snellefiets.daycreatures.bird;

import com.snellefiets.daycreatures.order.Mission;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.seat.Seat;
import com.snellefiets.daycreatures.seat.SeatReader;

/** Where somebody has told a bird to fly to. */
final class FlightOrder {

    private final EntityWinged bird;
    private final Mission mission;
    private Seat goal;

    FlightOrder(EntityWinged bird) {
        this.bird = bird;
        mission = new Mission(bird);
    }

    /** @throws IllegalArgumentException if it cannot sit there */
    void take(Order order) {
        int x = (int) Math.floor(order.place[0]);
        int z = (int) Math.floor(order.place[1]);
        Seat there = SeatReader.anything(Aviary.of(bird.worldObj).look, x, z);
        if (there == null) throw new IllegalArgumentException("there is no place to sit");
        mission.begin(order);
        goal = there;
    }

    /** {@code null} if there is none. */
    Order order() {
        return mission.order();
    }

    /** {@code null} if it may fly to wherever it wants. */
    Seat goal() {
        return goal;
    }

    /** In every tick, no matter what else it does. */
    void tick() {
        if (mission.isLate()) fail("it took too long");
    }

    void landed(Seat there) {
        if (there != goal) return;
        goal = null;
        mission.done();
    }

    void foundNoWay() {
        fail("it found no way to get there");
    }

    private void fail(String why) {
        goal = null;
        mission.fail(why);
    }

    void stop() {
        goal = null;
        mission.drop();
    }
}
