package com.snellefiets.daylib.api.window;

/** The parts of a window that shows everything a player wears and carries, each with its usual place. */
public enum BodyPart {

    /** From the helmet down to the boots. */
    ARMOR(8, 18, 1, 4),
    OFF_HAND(8, 90, 1, 1),
    /** Goggles, gloves, belt, the backpack on the back and the one in its own slot. */
    GEAR(100, 18, 1, 5),
    /** Everything else a player can wear. */
    EXTRAS(122, 18, 10, 50),
    INVENTORY(8, 114, 9, 27),
    HOTBAR(8, 172, 9, 9),
    /** The knapsack itself, followed by its contents. */
    KNAPSACK(176, 118, 7, 28);

    /** The room all parts take at their usual places, a margin around them included. */
    public static final int AREA_WIDTH = 308;
    public static final int AREA_HEIGHT = 197;

    private final SlotGrid grid;

    BodyPart(int x, int y, int columns, int size) {
        grid = new SlotGrid(x, y, columns, size);
    }

    /** The usual place. A window may put the part somewhere else. */
    public SlotGrid grid() {
        return grid;
    }

    /** How many slots of the player this part can show. */
    public int size() {
        return grid.size;
    }
}
