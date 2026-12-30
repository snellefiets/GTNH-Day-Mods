package com.snellefiets.daylib.api.window;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SlotGridTest {

    private final SlotGrid grid = new SlotGrid(100, 20, 3, 7);

    @Test
    void slotsFillOneRowAfterTheOther() {
        assertEquals(100, grid.x(0));
        assertEquals(20, grid.y(0));
        assertEquals(136, grid.x(2));
        assertEquals(100, grid.x(3));
        assertEquals(38, grid.y(3));
        assertEquals(56, grid.y(6));
    }

    @Test
    void aRowThatIsNotFullCountsToo() {
        assertEquals(54, grid.width());
        assertEquals(54, grid.height());
    }
}
