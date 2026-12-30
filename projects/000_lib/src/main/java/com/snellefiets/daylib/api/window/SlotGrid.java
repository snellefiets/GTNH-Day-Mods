package com.snellefiets.daylib.api.window;

/** A rectangle of slots in a window, filled row by row. */
public final class SlotGrid {

    public static final int SLOT_SIZE = 18;

    /** Where the first item is drawn, counted from the top left of the window. */
    public final int x;
    public final int y;
    public final int columns;
    /** How many slots there are, the last row may not be full. */
    public final int size;

    public SlotGrid(int x, int y, int columns, int size) {
        this.x = x;
        this.y = y;
        this.columns = columns;
        this.size = size;
    }

    /** Where the item of this slot is drawn. */
    public int x(int index) {
        return x + index % columns * SLOT_SIZE;
    }

    public int y(int index) {
        return y + index / columns * SLOT_SIZE;
    }

    public int width() {
        return columns * SLOT_SIZE;
    }

    public int height() {
        return (size + columns - 1) / columns * SLOT_SIZE;
    }
}
