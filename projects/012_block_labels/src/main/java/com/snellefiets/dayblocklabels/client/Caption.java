package com.snellefiets.dayblocklabels.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;

/** The small text above a part of the window. */
final class Caption {

    /** Every caption stands this far above what it describes. */
    private static final int HEIGHT = 10;

    private Caption() {}

    /** @param below top edge of what it describes */
    static void draw(FontRenderer font, String name, int x, int below) {
        font.drawString(I18n.format("gui.dayblocklabels." + name), x, below - HEIGHT, FlatButton.TEXT_COLOR);
    }
}
