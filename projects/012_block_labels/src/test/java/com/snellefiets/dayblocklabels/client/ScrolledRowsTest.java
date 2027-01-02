package com.snellefiets.dayblocklabels.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ScrolledRowsTest {

    private static final int VISIBLE = 4;
    private static final int SPACING = 11;
    private static final int HEIGHT = 10;

    private final ScrolledRows rows = new ScrolledRows(VISIBLE, SPACING, HEIGHT);

    @Test
    void rowLiesWhereItIsDrawn() {
        assertEquals(0, rows.at(0, 6));
        assertEquals(0, rows.at(9, 6));
        assertEquals(1, rows.at(11, 6));
        assertEquals(3, rows.at(42, 6));
    }

    @Test
    void nothingLiesInTheGapsAndOutside() {
        assertEquals(ScrolledRows.NONE, rows.at(-1, 6));
        assertEquals(ScrolledRows.NONE, rows.at(10, 6));
        assertEquals(ScrolledRows.NONE, rows.at(44, 6));
        assertEquals(ScrolledRows.NONE, rows.at(22, 2));
    }

    @Test
    void scrollingMovesTheRowsUnderTheMouse() {
        rows.scroll(2, 6);
        assertEquals(2, rows.at(0, 6));
    }

    @Test
    void scrollingEndsAtBothEnds() {
        rows.scroll(99, 6);
        assertEquals(2, rows.first());
        rows.scroll(-99, 6);
        assertEquals(0, rows.first());
    }

    @Test
    void shortListDoesNotScroll() {
        rows.scroll(1, VISIBLE);
        assertEquals(0, rows.first());
        assertFalse(rows.isTooLong(VISIBLE));
        assertTrue(rows.isTooLong(VISIBLE + 1));
    }

    @Test
    void goneRowsMoveTheRestBackIntoView() {
        rows.scroll(4, 8);
        rows.keepInRange(5);
        assertEquals(1, rows.first());
        rows.keepInRange(0);
        assertEquals(0, rows.first());
    }

    @Test
    void scrollbarReachesFromTopToBottom() {
        int count = 8;
        assertEquals(0, rows.barTop(count));
        rows.scroll(99, count);
        assertEquals(VISIBLE * SPACING - 1, rows.barTop(count) + rows.barHeight(count));
    }
}
