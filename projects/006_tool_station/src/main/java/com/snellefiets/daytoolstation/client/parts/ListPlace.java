package com.snellefiets.daytoolstation.client.parts;

import org.jetbrains.annotations.Nullable;

/** Where the list of parts is: directly below the description of the tool. */
final class ListPlace {

    /** As wide as the description. */
    static final int WIDTH = 126;
    static final int BORDER = 3;
    static final int NO_LINE = -1;

    private static final int LARGE_LINE = 18;
    private static final int SMALL_LINE = 10;
    /** At the bottom of the screen NEI has its search field and buttons. */
    private static final int NEI_BAR = 22;

    final int left;
    final int top;
    final int lineHeight;
    private final int lines;

    private ListPlace(int left, int top, int lineHeight, int lines) {
        this.left = left;
        this.top = top;
        this.lineHeight = lineHeight;
        this.lines = lines;
    }

    /** With small lines if there is not enough room, null = not even those fit. */
    @Nullable
    static ListPlace find(int left, int top, int screenHeight, int lines) {
        for (int lineHeight : new int[] { LARGE_LINE, SMALL_LINE }) {
            ListPlace place = new ListPlace(left, top, lineHeight, lines);
            if (place.bottom() <= screenHeight - NEI_BAR) return place;
        }
        return null;
    }

    int bottom() {
        return lineTop(lines) + BORDER;
    }

    int lineTop(int line) {
        return top + BORDER + line * lineHeight;
    }

    int lineAt(int x, int y) {
        boolean isInside = x >= left + BORDER && x < left + WIDTH - BORDER && y >= lineTop(0) && y < lineTop(lines);
        return isInside ? (y - lineTop(0)) / lineHeight : NO_LINE;
    }

    boolean touches(int x, int y, int width, int height) {
        return x < left + WIDTH && x + width > left && y < bottom() && y + height > top;
    }
}
