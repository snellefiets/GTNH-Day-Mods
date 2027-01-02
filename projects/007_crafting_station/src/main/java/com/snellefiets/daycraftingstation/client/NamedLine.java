package com.snellefiets.daycraftingstation.client;

import java.awt.Dimension;
import java.util.List;

import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import codechicken.lib.gui.GuiDraw;

/** A line of the text next to the mouse: a name with icons behind it. */
final class NamedLine implements GuiDraw.ITooltipLineHandler {

    private static final int HEIGHT = 12;
    private static final int ICON = 10;
    private static final int GAP = 3;
    private static final int WHITE = 0xFFFFFFFF;
    /** The text next to the mouse is far in front, its items have to be in front of that. */
    private static final int IN_FRONT = 400;

    private final String name;
    private final List<ItemStack> icons;

    private NamedLine(String name, List<ItemStack> icons) {
        this.name = name;
        this.icons = icons;
    }

    /** NEI only takes text. A line that draws itself is announced and then stands there as a number. */
    static String asText(String name, List<ItemStack> icons) {
        if (icons.isEmpty()) return name;
        return GuiDraw.TOOLTIP_HANDLER + GuiDraw.getTipLineId(new NamedLine(name, icons));
    }

    private int nameWidth() {
        return GuiDraw.fontRenderer.getStringWidth(name);
    }

    @Override
    public Dimension getSize() {
        return new Dimension(nameWidth() + GAP + icons.size() * ICON, HEIGHT);
    }

    @Override
    public void draw(int x, int y) {
        GuiDraw.fontRenderer.drawStringWithShadow(name, x, y, WHITE);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT);
        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glTranslatef(0, 0, IN_FRONT);
        IconRow.draw(icons, x + nameWidth() + GAP, y - 1, ICON);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }
}
