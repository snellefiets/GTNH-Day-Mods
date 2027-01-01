package com.snellefiets.dayblocklabels.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** The window without anything in it, put together from the picture of Minecraft's chest. */
final class WindowFrame extends Gui {

    /** The inventory of the player with everything below it. */
    static final int INVENTORY_HEIGHT = 96;
    /** The lowest strip of the inventory, below the hotbar. */
    static final int BORDER_HEIGHT = 7;

    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final int WIDTH = 176;
    private static final int HEADER_HEIGHT = 17;
    private static final int INVENTORY_V = 126;
    /** A piece of the frame without slots and without corners. */
    private static final int EMPTY_HEIGHT = 12;

    /**
     * Leaves the picture of the chest bound.
     *
     * @param bottomHeight this much of the inventory stands at the bottom
     */
    void draw(int left, int top, int height, int bottomHeight) {
        GL11.glColor4f(1, 1, 1, 1);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(CHEST);
        drawTexturedModalRect(left, top, 0, 0, WIDTH, HEADER_HEIGHT);
        int bottomY = height - bottomHeight;
        for (int y = HEADER_HEIGHT; y < bottomY; y += EMPTY_HEIGHT) {
            drawTexturedModalRect(left, top + y, 0, INVENTORY_V, WIDTH, Math.min(EMPTY_HEIGHT, bottomY - y));
        }
        int bottomV = INVENTORY_V + INVENTORY_HEIGHT - bottomHeight;
        drawTexturedModalRect(left, top + bottomY, 0, bottomV, WIDTH, bottomHeight);
    }
}
