package com.snellefiets.dayoutfitchest.window;

/** The parts of the window. Together they show an outfit the way the player knows it from the inventory. */
public enum Section {

    /** From the helmet down to the boots. */
    ARMOR(8, 18, 1, 4),
    OFF_HAND(8, 90, 1, 1),
    /** Goggles, gloves, belt, the backpack on the back and the one in its own slot. */
    GEAR(100, 18, 1, 5),
    /** Everything else a player can wear. That is a lot of slots, but hardly anyone uses more than a few. */
    EXTRAS(122, 18, 10, 50),
    INVENTORY(8, 114, 9, 27),
    HOTBAR(8, 172, 9, 9),
    /** The knapsack itself, followed by its contents. */
    KNAPSACK(176, 118, 7, 28);

    public static final int SLOT_SIZE = 18;
    /** All slots of the window together. */
    static final int CELLS = KNAPSACK.cell(KNAPSACK.size);

    /** Where the first item is drawn, counted from the top left of the window. */
    public final int x;
    public final int y;
    public final int columns;
    public final int size;

    Section(int x, int y, int columns, int size) {
        this.x = x;
        this.y = y;
        this.columns = columns;
        this.size = size;
    }

    /** The number of this slot among all slots of the window. */
    int cell(int index) {
        int before = 0;
        for (Section section : values()) {
            if (section == this) break;
            before += section.size;
        }
        return before + index;
    }

    public int width() {
        return columns * SLOT_SIZE;
    }

    public int height() {
        return (size + columns - 1) / columns * SLOT_SIZE;
    }
}
