package com.snellefiets.daycraftingstation.client.recipe;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daycraftingstation.client.Layer;

import codechicken.lib.vec.Rectangle4i;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.theme.UIRecipeTexture;

/** Draws the list beside a recipe. */
final class NeedsPainter {

    private static final int TO_EDGE = 6;
    private static final int PICTURE = 16;
    private static final int TO_TEXT = 4;
    private static final int TEXT_IN_LINE = 5;
    private static final int TEXT = 0xFF404040;
    private static final int MISSING = 0xFFB00000;

    private NeedsPainter() {}

    private static FontRenderer font() {
        return Minecraft.getMinecraft().fontRenderer;
    }

    private static String heading() {
        return StatCollector.translateToLocal("daycraftingstation.needs");
    }

    static int width(List<NeedsLine> lines) {
        int widest = font().getStringWidth(heading());
        for (NeedsLine line : lines) {
            widest = Math.max(widest, PICTURE + TO_TEXT + font().getStringWidth(line.text));
        }
        return widest + 2 * TO_EDGE;
    }

    static void draw(Rectangle4i place, List<NeedsLine> lines, int shown) {
        Layer.onWindow(() -> {
            UIRecipeTexture.WIDGET.draw(place.x, place.y, place.w, place.h);
            for (int i = 0; i < shown; i++) drawPicture(place, i, lines.get(i).needed.picture.get());
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            int x = place.x + TO_EDGE;
            font().drawString(heading(), x, place.y + TO_EDGE, TEXT);
            for (int i = 0; i < shown; i++) {
                NeedsLine line = lines.get(i);
                int color = line.isEnough ? TEXT : MISSING;
                font().drawString(line.text, x + PICTURE + TO_TEXT, lineTop(place, i) + TEXT_IN_LINE, color);
            }
            if (shown < lines.size()) {
                String rest = StatCollector
                    .translateToLocalFormatted("daycraftingstation.needs.more", lines.size() - shown);
                font().drawString(rest, x, lineTop(place, shown), TEXT);
            }
        });
    }

    private static int lineTop(Rectangle4i place, int line) {
        return place.y + ListPlace.HEAD + line * ListPlace.LINE_HEIGHT;
    }

    /** Without the number that a stack has in its corner, it stands beside it. */
    private static void drawPicture(Rectangle4i place, int line, ItemStack item) {
        ItemStack single = item.copy();
        single.stackSize = 1;
        GuiContainerManager.drawItem(place.x + TO_EDGE, lineTop(place, line), single);
    }
}
