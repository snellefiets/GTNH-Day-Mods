package com.snellefiets.daycraftingstation.client;

import codechicken.lib.vec.Rectangle4i;

/** Where on the screen the tabs are. The first one is for all chests together, after it comes one for each chest. */
public final class TabPlaces {

    static final int NONE = -1;

    private static final int SIZE = 21;
    private static final int STEP = 22;
    private static final int PER_ROW = 8;
    /** The search field of NEI is at the very bottom. */
    private static final int FREE_AT_BOTTOM = 24;
    /** The buttons of NEI are at the very top. */
    private static final int FREE_AT_TOP = 22;
    private static final int GAP_BESIDE = 4;

    private final int count;
    private final boolean below;
    private final int top;
    private final int left;
    private final int perRow;

    /** @param window as it is right now, other mods can make it higher */
    TabPlaces(int screenWidth, int screenHeight, Rectangle4i window, int chests) {
        count = chests == 0 ? 0 : chests + 1;
        int bottom = window.y + window.h;
        int tabsPerRow = perRowBelow(screenWidth, screenHeight, window);
        below = bottom + rows(tabsPerRow) * STEP <= screenHeight;
        if (below) {
            perRow = tabsPerRow;
            // On a small screen in front of the chest area, if they need the room
            left = Math.min(window.x, screenWidth - perRow * STEP);
            top = bottom;
        } else {
            top = Math.max(window.y, FREE_AT_TOP);
            perRow = perRow(screenHeight - top);
            left = window.x + window.w + GAP_BESIDE;
        }
    }

    /** Small screen: first down over the search field, and in front of the chest area only if that is not enough. */
    private int perRowBelow(int screenWidth, int screenHeight, Rectangle4i window) {
        int bottom = window.y + window.h;
        int wanted = Math.max(PER_ROW, perRow(screenHeight - FREE_AT_BOTTOM - bottom));
        int toEdge = (screenWidth - window.x) / STEP;
        if (wanted <= toEdge) return wanted;
        return Math.min(screenWidth / STEP, Math.max(toEdge, perRow(screenHeight - bottom)));
    }

    private int rows(int tabsPerRow) {
        return (count + tabsPerRow - 1) / tabsPerRow;
    }

    private int perRow(int height) {
        int rows = Math.max(1, height / STEP);
        return Math.max(1, (count + rows - 1) / rows);
    }

    int count() {
        return count;
    }

    Rectangle4i at(int index) {
        return new Rectangle4i(left + index % perRow * STEP, top + index / perRow * STEP, SIZE, SIZE);
    }

    /** Does it hang directly on the lower edge of the window? */
    boolean hangsOnWindow(int index) {
        return below && index < perRow;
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
