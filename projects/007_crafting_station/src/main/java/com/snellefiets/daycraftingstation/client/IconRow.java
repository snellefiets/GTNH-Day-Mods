package com.snellefiets.daycraftingstation.client;

import java.util.List;

import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import codechicken.nei.guihook.GuiContainerManager;

/** Items side by side, smaller than in a slot. */
final class IconRow {

    private static final float SLOT_SIZE = 16;
    /** In front of a picture that is at the same place. */
    private static final int IN_FRONT = 32;

    private IconRow() {}

    /** NEI leaves out what cannot be drawn, so nothing has to be caught here. */
    static void draw(List<ItemStack> icons, int x, int y, int size) {
        for (int i = 0; i < icons.size(); i++) {
            GL11.glPushMatrix();
            GL11.glTranslatef(x + i * size, y, IN_FRONT);
            GL11.glScalef(size / SLOT_SIZE, size / SLOT_SIZE, 1);
            GuiContainerManager.drawItem(0, 0, icons.get(i));
            GL11.glPopMatrix();
        }
    }
}
