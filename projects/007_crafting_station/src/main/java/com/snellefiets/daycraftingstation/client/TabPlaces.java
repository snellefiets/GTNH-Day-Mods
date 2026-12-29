package com.snellefiets.daycraftingstation.client;

import codechicken.lib.vec.Rectangle4i;

/** Where on the screen the tabs are. The first one is for all chests together, after it comes one for each chest. */
public final class TabPlaces {

    static final int NONE = -1;

    /** Tinkers draws the crafting window this large, always in the middle of the screen. */
    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = 166;

    private static final int SIZE = 21;
    private static final int STEP = 22;
    private static final int PER_ROW = 8;
    /** The search field of NEI is at the very bottom. */
    private static final int FREE_AT_BOTTOM = 24;

    private final int count;
    private final int top;
    private final int left;
    private final int perRow;

    TabPlaces(int screenWidth, int screenHeight, int chests) {
        count = chests == 0 ? 0 : chests + 1;
        top = (screenHeight - WINDOW_HEIGHT) / 2 + WINDOW_HEIGHT;
        int windowLeft = (screenWidth - WINDOW_WIDTH) / 2;
        int wanted = Math.max(PER_ROW, perRow(screenHeight - FREE_AT_BOTTOM - top));
        int toEdge = (screenWidth - windowLeft) / STEP;
        if (wanted <= toEdge) {
            left = windowLeft;
            perRow = wanted;
            return;
        }
        // Small screen: first down over the search field, and in front of the chest area only if that is not enough
        perRow = Math.min(screenWidth / STEP, Math.max(toEdge, perRow(screenHeight - top)));
        left = Math.min(windowLeft, screenWidth - perRow * STEP);
    }

    private int perRow(int height) {
        int rows = Math.max(1, height / STEP);
        return (count + rows - 1) / rows;
    }

    int count() {
        return count;
    }

    Rectangle4i at(int index) {
        return new Rectangle4i(left + index % perRow * STEP, top + index / perRow * STEP, SIZE, SIZE);
    }

    boolean isInFirstRow(int index) {
        return index < perRow;
    }

    /** {@link #NONE} = there is no tab. */
    int indexAt(int x, int y) {
        for (int index = 0; index < count; index++) if (at(index).contains(x, y)) return index;
        return NONE;
    }

    boolean cover(Rectangle4i area) {
        for (int index = 0; index < count; index++) if (at(index).intersects(area)) return true;
        return false;
    }
}
