package com.snellefiets.daycraftingstation.client.recipe;

import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import codechicken.lib.vec.Rectangle4i;

/** Finds room for the list to the right of a recipe window. */
final class ListPlace {

    static final int LINE_HEIGHT = 17;
    /** From the upper edge to the first line, with the heading in between. */
    static final int HEAD = 16;
    /** The line that says how many are missing. */
    static final int REST_HEIGHT = 10;
    private static final int FOOT = 4;
    private static final int TO_WINDOW = 2;
    /** NEI has its search field at the bottom and its page buttons at the top. */
    private static final int TO_SCREEN_BOTTOM = 22;
    private static final int TO_SCREEN_TOP = 20;

    private final Rectangle4i window;
    private final int screenWidth;
    private final int screenHeight;
    private final Predicate<Rectangle4i> taken;

    /** @param taken whether something of the recipe window is in the way there */
    ListPlace(Rectangle4i window, int screenWidth, int screenHeight, Predicate<Rectangle4i> taken) {
        this.window = window;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.taken = taken;
    }

    /** Below what is in the way or beside it, wherever more lines fit. Null if not even one does. */
    @Nullable
    Rectangle4i find(int width, int lines) {
        Rectangle4i below = below(width, lines);
        Rectangle4i beside = beside(width, lines);
        if (below == null) return beside;
        return beside != null && beside.h > below.h ? beside : below;
    }

    private Rectangle4i below(int width, int lines) {
        int x = window.x + window.w + TO_WINDOW;
        int y = Math.max(TO_SCREEN_TOP, window.y);
        while (y < window.y + window.h && taken.test(new Rectangle4i(x, y, width, height(1)))) y++;
        return at(x, y, width, lines);
    }

    private Rectangle4i beside(int width, int lines) {
        int x = window.x + window.w + TO_WINDOW;
        int y = Math.max(TO_SCREEN_TOP, window.y);
        while (x + width <= screenWidth && taken.test(new Rectangle4i(x, y, width, height(1)))) x++;
        return at(x, y, width, lines);
    }

    @Nullable
    private Rectangle4i at(int x, int y, int width, int lines) {
        if (x + width > screenWidth) return null;
        int free = screenHeight - TO_SCREEN_BOTTOM - y;
        int fitting = linesIn(free, lines);
        if (fitting < 1) return null;
        return new Rectangle4i(x, y, width, Math.min(free, height(lines)));
    }

    static int height(int lines) {
        return HEAD + lines * LINE_HEIGHT + FOOT;
    }

    /** So many of the lines fit into this height. If not all do, there is room for the line with the rest. */
    static int linesIn(int height, int lines) {
        if (height(lines) <= height) return lines;
        return Math.max(0, (height - height(0) - REST_HEIGHT) / LINE_HEIGHT);
    }
}
