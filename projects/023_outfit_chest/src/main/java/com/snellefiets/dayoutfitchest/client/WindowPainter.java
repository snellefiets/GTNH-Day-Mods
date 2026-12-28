package com.snellefiets.dayoutfitchest.client;

import net.minecraft.client.gui.Gui;

/** Draws the parts of a window in the colors of Minecraft. All positions are on the screen, borders included. */
final class WindowPainter {

    private static final int OUTLINE = 0xFF000000;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int DARK = 0xFF555555;
    private static final int PANEL = 0xFFC6C6C6;
    private static final int TRAY = 0xFFB4B4B4;
    private static final int SHADOW = 0xFF373737;
    private static final int SLOT = 0xFF8B8B8B;
    private static final int BACKDROP = 0xFF000000;

    private WindowPainter() {}

    static void panel(int x, int y, int width, int height) {
        int right = x + width;
        int bottom = y + height;
        Gui.drawRect(x, y, right, bottom, OUTLINE);
        Gui.drawRect(x + 1, y + 1, right - 1, bottom - 1, DARK);
        Gui.drawRect(x + 1, y + 1, right - 3, bottom - 3, LIGHT);
        Gui.drawRect(x + 3, y + 3, right - 3, bottom - 3, PANEL);
    }

    static void slot(int x, int y, int size) {
        sunkenBorder(x, y, size, size);
        Gui.drawRect(x + 1, y + 1, x + size - 1, y + size - 1, SLOT);
    }

    /** A flat area for slots that only show up when they are needed. */
    static void tray(int x, int y, int width, int height) {
        sunkenBorder(x, y, width, height);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + height - 1, TRAY);
    }

    /** The black box behind the figure, as in the inventory. */
    static void backdrop(int x, int y, int width, int height) {
        sunkenBorder(x, y, width, height);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + height - 1, BACKDROP);
    }

    private static void sunkenBorder(int x, int y, int width, int height) {
        Gui.drawRect(x, y, x + width, y + height, LIGHT);
        Gui.drawRect(x, y, x + width - 1, y + height - 1, SHADOW);
    }
}
