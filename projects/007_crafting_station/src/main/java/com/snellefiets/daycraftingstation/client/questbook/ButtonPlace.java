package com.snellefiets.daycraftingstation.client.questbook;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import codechicken.lib.vec.Rectangle4i;

/** Finds a free place for the quest book in the title line of a window, as far right as possible. */
final class ButtonPlace {

    static final int SIZE = 12;
    private static final int TO_TOP = 4;
    private static final int TO_EDGE = 5;
    private static final int GAP = 2;
    /** Further left stands the title. Nobody tells how long it is. */
    private static final int THIRD = 3;

    private ButtonPlace() {}

    /**
     * @param taken slots and buttons of the window
     * @return in the title line, otherwise outside at the top right corner
     */
    static Rectangle4i find(Rectangle4i window, List<Rectangle4i> taken) {
        int right = window.x + window.w;
        int y = window.y + TO_TOP;
        int x = right - TO_EDGE - SIZE;
        while (x >= right - window.w / THIRD) {
            Rectangle4i place = new Rectangle4i(x, y, SIZE, SIZE);
            Rectangle4i inTheWay = firstTouching(place, taken);
            if (inTheWay == null) return place;
            x = inTheWay.x - GAP - SIZE;
        }
        return new Rectangle4i(right + GAP, y, SIZE, SIZE);
    }

    @Nullable
    private static Rectangle4i firstTouching(Rectangle4i place, List<Rectangle4i> taken) {
        for (Rectangle4i other : taken) if (place.intersects(other)) return other;
        return null;
    }
}
