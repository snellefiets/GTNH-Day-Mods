package com.snellefiets.daycraftingstation.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.Tab;

import codechicken.lib.vec.Rectangle4i;
import codechicken.nei.guihook.GuiContainerManager;

/** Draws the tabs below the crafting window. */
final class TabPainter {

    /** Surface, light edge, dark edge and text of a tab. */
    private enum Look {

        OPEN(0xFFC6C6C6, 0xFFFFFFFF, 0xFF555555, 0xFF404040),
        CLOSED(0xFF8E8E8E, 0xFFB4B4B4, 0xFF4C4C4C, 0xFFFFFFFF),
        HOVERED(0xFFA9B2C9, 0xFFDDE3F2, 0xFF5A627A, 0xFFFFFFFF);

        final int surface;
        final int light;
        final int dark;
        final int text;

        Look(int surface, int light, int dark, int text) {
            this.surface = surface;
            this.light = light;
            this.dark = dark;
            this.text = text;
        }
    }

    /** The open tab reaches this far over the edge of the window. */
    private static final int OVERLAP = 3;
    private static final int PICTURE = 16;
    /** So large are one, two or three icons. All of them fit side by side over the picture. */
    private static final int[] ICON_SIZES = { 10, 8, 6 };
    private static final int ICONS_TO_EDGE = 2;

    private static final int FRAME = 0xFF000000;
    private static final String[] STAR = { "...#...", "..###..", "#######", ".#####.", ".##.##.", "##...##" };
    private static final int STAR_TO_EDGE = 2;
    private static final int GOLD = 0xFFFFC81E;
    private static final int SHADOW = 0xFF3A2A00;

    private final List<Tab> tabs;
    private final TabPlaces places;

    TabPainter(List<Tab> tabs, TabPlaces places) {
        this.tabs = tabs;
        this.places = places;
    }

    void draw(int openTab, int mainChest, int hoveredIndex) {
        Layer.onWindow(() -> drawAll(openTab, mainChest, hoveredIndex));
    }

    private void drawAll(int openTab, int mainChest, int hoveredIndex) {
        // Also paints over what lies further in front. After that the pictures are visible in front of it
        GL11.glDepthFunc(GL11.GL_ALWAYS);
        drawBoxes(openTab, hoveredIndex);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        drawPictures();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        for (int i = 0; i < tabs.size(); i++) if (tabs.get(i).number == mainChest) drawStar(places.at(i + 1));
    }

    private void drawBoxes(int openTab, int hoveredIndex) {
        for (int index = 0; index < places.count(); index++) {
            int number = index == 0 ? CombinedStorage.NONE : tabs.get(index - 1).number;
            Look look = index == hoveredIndex ? Look.HOVERED : Look.CLOSED;
            if (number == openTab) look = Look.OPEN;
            drawBox(places.at(index), look, places.hangsOnWindow(index));
            if (index == 0) drawWord(places.at(index), look);
        }
    }

    /** The first row hangs on the window, the open tab without a dividing line. */
    private static void drawBox(Rectangle4i place, Look look, boolean atWindow) {
        boolean joined = look == Look.OPEN && atWindow;
        int left = place.x;
        int right = place.x + place.w;
        int bottom = place.y + place.h;
        int top = joined ? place.y - OVERLAP : place.y;
        int innerTop = joined ? top : top + 1;
        Gui.drawRect(left, top, right, bottom, FRAME);
        Gui.drawRect(left + 1, innerTop, right - 1, bottom - 1, look.surface);
        Gui.drawRect(left + 1, innerTop, left + 2, bottom - 1, look.light);
        if (!joined) Gui.drawRect(left + 1, innerTop, right - 1, innerTop + 1, look.light);
        Gui.drawRect(right - 2, innerTop, right - 1, bottom - 1, look.dark);
        Gui.drawRect(left + 1, bottom - 2, right - 1, bottom - 1, look.dark);
    }

    private static void drawWord(Rectangle4i place, Look look) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String text = StatCollector.translateToLocal("daycraftingstation.tab.all");
        int x = place.x + center(place.w, font.getStringWidth(text) - 1);
        int y = place.y + center(place.h, font.FONT_HEIGHT - 2);
        font.drawString(text, x, y, look.text, look != Look.OPEN);
    }

    private void drawPictures() {
        for (int i = 0; i < tabs.size(); i++) {
            Rectangle4i place = places.at(i + 1);
            int x = place.x + center(place.w, PICTURE);
            int y = place.y + center(place.h, PICTURE);
            if (tabs.get(i).picture != null) GuiContainerManager.drawItem(x, y, tabs.get(i).picture);
            drawIcons(place, tabs.get(i).marks.iconsOfFirst());
        }
    }

    /** At the top left, so that the star at the bottom right never covers one. */
    private static void drawIcons(Rectangle4i place, List<ItemStack> icons) {
        if (icons.isEmpty()) return;
        List<ItemStack> shown = icons.subList(0, Math.min(icons.size(), ICON_SIZES.length));
        IconRow.draw(shown, place.x + ICONS_TO_EDGE, place.y + ICONS_TO_EDGE, ICON_SIZES[shown.size() - 1]);
    }

    private static int center(int available, int size) {
        return (available - size + 1) / 2;
    }

    /** In the bottom right corner, with a dark copy underneath, so that it stands out from every chest. */
    private static void drawStar(Rectangle4i place) {
        int x = place.x + place.w - STAR_TO_EDGE - STAR[0].length();
        int y = place.y + place.h - STAR_TO_EDGE - STAR.length;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) drawStar(x + dx, y + dy, SHADOW);
        }
        drawStar(x, y, GOLD);
    }

    private static void drawStar(int x, int y, int color) {
        for (int row = 0; row < STAR.length; row++) {
            for (int column = 0; column < STAR[row].length(); column++) {
                if (STAR[row].charAt(column) != '#') continue;
                Gui.drawRect(x + column, y + row, x + column + 1, y + row + 1, color);
            }
        }
    }
}
