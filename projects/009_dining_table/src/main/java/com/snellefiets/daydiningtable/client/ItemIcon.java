package com.snellefiets.daydiningtable.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** An item at a fixed place in the window, drawn like in a slot. */
final class ItemIcon {

    static final int SIZE = 16;

    final ItemStack stack;
    private final String amount;
    private final int x;
    private final int y;

    ItemIcon(ItemStack stack, String amount, int x, int y) {
        this.stack = stack;
        this.amount = amount;
        this.x = x;
        this.y = y;
    }

    void draw(Minecraft mc, RenderItem renderer) {
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        RenderHelper.enableGUIStandardItemLighting();
        renderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
        renderer.renderItemOverlayIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y, amount);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** As with the slots of Minecraft, one pixel around it still counts. */
    boolean contains(int pointX, int pointY) {
        return pointX >= x - 1 && pointX <= x + SIZE && pointY >= y - 1 && pointY <= y + SIZE;
    }
}
