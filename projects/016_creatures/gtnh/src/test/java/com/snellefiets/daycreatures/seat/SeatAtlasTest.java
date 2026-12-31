package com.snellefiets.daycreatures.seat;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class SeatAtlasTest {

    private static final int LONG_ENOUGH = 1000;
    private static final int AROUND = 20;
    private static final int TWO_MINUTES = 2400;

    private final DrawnSeats world = new DrawnSeats();
    private final SeatAtlas atlas = new SeatAtlas(world);
    private long now = 1;

    private void look() {
        for (int i = 0; i < LONG_ENOUGH && !atlas.ready(0, 0, AROUND); i++) atlas.tick(now++);
        assertTrue(atlas.ready(0, 0, AROUND));
    }

    @Test
    void knowsEveryPostOfAFence() {
        for (int x = -5; x <= 5; x++) world.build(x, FEET, 3, 1);
        look();
        assertEquals(
            11,
            atlas.near(0, 0, AROUND)
                .size());
    }

    @Test
    void forgetsWhatWasTornDown() {
        world.build(2, FEET, 2, 1);
        look();
        world.set(2, FEET, 2, Kind.FREE);
        now += TWO_MINUTES + 1;
        atlas.tick(now);
        look();
        assertEquals(
            0,
            atlas.near(0, 0, AROUND)
                .size());
    }

    @Test
    void aHugeFactoryDoesNotFillTheMemoryAndItsChimneyIsKnown() {
        for (int x = 0; x < 16; x += 2) for (int z = 0; z < 16; z += 2) world.build(x, FEET, z, 1);
        for (int y = 0; y < 12; y++) world.build(8, FEET + y, 8, 1);
        look();
        List<Seat> seats = atlas.near(8, 8, 12);
        assertTrue(seats.size() <= 12, seats.size() + " seats");
        assertTrue(
            seats.stream()
                .anyMatch(seat -> seat.y == FEET + 12));
    }
}
