package com.snellefiets.daylib.glass.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Draws the small box and the report, so that both look the same. */
final class GlassPainter {

    /** Between the frame and the page. */
    static final int PADDING = 6;

    private static final int FRAME = 0xFFB08A3C;
    private static final int GROUND = 0xE61B1814;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final RenderItem icons = new RenderItem();

    void frame(int left, int top, int width, int height) {
        int right = left + width;
        int bottom = top + height;
        Gui.drawRect(left, top, right, bottom, GROUND);
        Gui.drawRect(left, top, right, top + 1, FRAME);
        Gui.drawRect(left, bottom - 1, right, bottom, FRAME);
        Gui.drawRect(left, top + 1, left + 1, bottom - 1, FRAME);
        Gui.drawRect(right - 1, top + 1, right, bottom - 1, FRAME);
    }

    void page(Page page, int left, int top) {
        for (Page.Picture picture : page.pictures) icon(picture.subject, left, top + picture.y);
        for (Page.Text text : page.texts) {
            mc.fontRenderer.drawStringWithShadow(text.text, left + text.x, top + text.y, text.color);
        }
    }

    private void icon(ItemStack stack, int x, int y) {
        GL11.glColor4f(1, 1, 1, 1);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        icons.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
    }
}
