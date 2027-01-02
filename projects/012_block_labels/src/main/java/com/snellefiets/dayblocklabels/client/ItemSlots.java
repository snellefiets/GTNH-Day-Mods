package com.snellefiets.dayblocklabels.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.snellefiets.dayblocklabels.label.Label;
import com.snellefiets.dayblocklabels.label.LabelLayout;

/** The pictures of the items on the label. All coordinates count from the corner of the window. */
final class ItemSlots extends Gui {

    /** An empty slot in the picture of Minecraft's chest. */
    private static final int SLOT_U = 7;
    private static final int SLOT_V = 17;
    private static final int SIZE = 18;
    private static final int ITEM_SIZE = 16;
    private static final int HIGHLIGHT = 0x80FFFFFF;

    private final int x;
    private final int y;

    /** @param x where the first item begins, its slot is one pixel larger on every side */
    ItemSlots(int x, int y) {
        this.x = x - 1;
        this.y = y;
    }

    /** @return which slot is there, otherwise -1 */
    int at(int mouseX, int mouseY) {
        int right = mouseX - x;
        int down = mouseY - y;
        return right >= 0 && right < LabelLayout.MAX_ITEMS * SIZE && down >= 0 && down < SIZE ? right / SIZE : -1;
    }

    /** The picture of the chest has to be bound already. */
    void drawBackground(int guiLeft, int guiTop) {
        for (int i = 0; i < LabelLayout.MAX_ITEMS; i++) {
            drawTexturedModalRect(guiLeft + x + i * SIZE, guiTop + y, SLOT_U, SLOT_V, SIZE, SIZE);
        }
    }

    /** @param hovered this one is highlighted, -1 for none */
    void drawItems(Minecraft mc, RenderItem renderer, Label label, int hovered) {
        for (int i = 0; i < LabelLayout.MAX_ITEMS; i++) {
            int left = x + 1 + i * SIZE;
            if (label.item(i) != null) drawItem(mc, renderer, label.item(i), left);
            GL11.glDisable(GL11.GL_LIGHTING);
            if (i == hovered) highlight(left);
        }
    }

    private void drawItem(Minecraft mc, RenderItem renderer, ItemStack item, int left) {
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        renderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), item, left, y + 1);
        RenderHelper.disableStandardItemLighting();
    }

    private void highlight(int left) {
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColorMask(true, true, true, false);
        drawGradientRect(left, y + 1, left + ITEM_SIZE, y + 1 + ITEM_SIZE, HIGHLIGHT, HIGHLIGHT);
        GL11.glColorMask(true, true, true, true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }
}
