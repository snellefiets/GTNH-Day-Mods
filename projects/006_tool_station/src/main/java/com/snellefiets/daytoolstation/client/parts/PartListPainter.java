package com.snellefiets.daytoolstation.client.parts;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daytoolstation.client.parts.OpenStation.PartSlot;

import codechicken.nei.guihook.GuiContainerManager;

/** Draws the list of parts, in the colors of Tinkers' description above it. */
final class PartListPainter {

    private static final int OUTER_BORDER = 0xFF000000;
    private static final int INNER_BORDER = 0xFF555555;
    private static final int BACKGROUND = 0xFF212121;
    private static final int HOVER_LIGHT = 0x40FFFFFF;
    private static final int TEXT = 0xFFFFFFFF;

    private static final int PICTURE_SIZE = 16;
    private static final int GAP = 2;

    private PartListPainter() {}

    /** @param hoveredLine NO_LINE if the mouse is elsewhere */
    static void draw(ListPlace place, List<PartSlot> parts, int hoveredLine) {
        prepareFlatDrawing();
        drawFrame(place);
        if (hoveredLine != ListPlace.NO_LINE) drawHover(place, hoveredLine);
        for (int line = 0; line < parts.size(); line++) {
            drawPicture(place, line, parts.get(line).part.picture);
            prepareFlatDrawing();
            drawName(place, line, parts.get(line).part.name());
        }
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    private static void prepareFlatDrawing() {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
    }

    private static void drawFrame(ListPlace place) {
        int right = place.left + ListPlace.WIDTH;
        int bottom = place.bottom();
        int inner = ListPlace.BORDER;
        Gui.drawRect(place.left, place.top, right, bottom, OUTER_BORDER);
        Gui.drawRect(place.left + 1, place.top + 1, right - 1, bottom - 1, INNER_BORDER);
        Gui.drawRect(place.left + inner, place.top + inner, right - inner, bottom - inner, BACKGROUND);
    }

    private static void drawHover(ListPlace place, int line) {
        int right = place.left + ListPlace.WIDTH - ListPlace.BORDER;
        Gui.drawRect(
            place.left + ListPlace.BORDER,
            place.lineTop(line),
            right,
            place.lineTop(line) + place.lineHeight,
            HOVER_LIGHT);
    }

    private static int pictureSize(ListPlace place) {
        return place.lineHeight - GAP;
    }

    private static void drawPicture(ListPlace place, int line, ItemStack picture) {
        float scale = (float) pictureSize(place) / PICTURE_SIZE;
        GL11.glPushMatrix();
        GL11.glTranslatef(place.left + ListPlace.BORDER + GAP, place.lineTop(line) + GAP / 2F, 0);
        GL11.glScalef(scale, scale, 1);
        GuiContainerManager.drawItem(0, 0, picture);
        GL11.glPopMatrix();
    }

    private static void drawName(ListPlace place, int line, String name) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int x = place.left + ListPlace.BORDER + GAP + pictureSize(place) + GAP;
        int y = place.lineTop(line) + (place.lineHeight - font.FONT_HEIGHT) / 2 + 1;
        int width = place.left + ListPlace.WIDTH - ListPlace.BORDER - x;
        font.drawString(font.trimStringToWidth(name, width), x, y, TEXT);
    }
}
