package com.snellefiets.daytoolstation.client;

import static com.snellefiets.daytoolstation.client.ButtonLayout.BUTTON_SIZE;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Items;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daytoolstation.repair.RepairMode;

/** Draws the three buttons. */
final class ButtonPainter {

    private static final int BORDER = 0xFF1E1E1E;
    private static final int IDLE = 0xFF8B8B8B;
    private static final int IDLE_LIGHT = 0xFFD7D7D7;
    private static final int IDLE_DARK = 0xFF555555;
    private static final int SELECTED = 0xFF5E965E;
    private static final int SELECTED_LIGHT = 0xFF96CD96;
    private static final int SELECTED_DARK = 0xFF375F37;
    private static final int HOVER_LIGHT = 0x40FFFFFF;
    private static final int DURABILITY_BAR = 0xFF00FF00;
    private static final int BLACK = 0xFF000000;

    private static final int ICON_SIZE = 16;
    /** How far the ingots are below the top edge of the button. */
    private static final int ONLY_INGOT = 1;
    private static final int UPPER_INGOT = -1;
    private static final int LOWER_INGOT = 3;

    private static final int BAR_LEFT = 3;
    private static final int BAR_TOP = 13;
    private static final int BAR_WIDTH = 12;
    private static final int BAR_HEIGHT = 2;

    private ButtonPainter() {}

    static void draw(GuiContainer gui, int mouseX, int mouseY) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        RepairMode hovered = ButtonLayout.buttonAt(gui, mouseX, mouseY);
        for (RepairMode button : RepairMode.values()) {
            int x = ButtonLayout.left(gui, button);
            int y = ButtonLayout.top(gui);
            drawButton(x, y, button == ChoiceSetting.choice());
            drawIcon(gui, x, y, button);
            if (button == hovered) Gui.drawRect(x + 1, y + 1, x + BUTTON_SIZE - 1, y + BUTTON_SIZE - 1, HOVER_LIGHT);
        }
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    /** The selected one looks pressed: dark at the top left, light at the bottom right. */
    private static void drawButton(int x, int y, boolean selected) {
        int right = x + BUTTON_SIZE - 1;
        int bottom = y + BUTTON_SIZE - 1;
        int topLeft = selected ? SELECTED_DARK : IDLE_LIGHT;
        int bottomRight = selected ? SELECTED_LIGHT : IDLE_DARK;
        Gui.drawRect(x, y, x + BUTTON_SIZE, y + BUTTON_SIZE, BORDER);
        Gui.drawRect(x + 1, y + 1, right, bottom, bottomRight);
        Gui.drawRect(x + 1, y + 1, right - 1, bottom - 1, topLeft);
        Gui.drawRect(x + 2, y + 2, right - 1, bottom - 1, selected ? SELECTED : IDLE);
    }

    private static void drawIcon(GuiContainer gui, int x, int y, RepairMode button) {
        switch (button) {
            case SINGLE -> drawIngot(gui, x, y + ONLY_INGOT);
            case WHOLE_INGOTS -> {
                drawIngot(gui, x, y + UPPER_INGOT);
                drawIngot(gui, x, y + LOWER_INGOT);
            }
            case FULL -> {
                drawIngot(gui, x, y + UPPER_INGOT);
                drawDurabilityBar(x + BAR_LEFT, y + BAR_TOP);
            }
        }
    }

    /** Like the bar of an intact tool. */
    private static void drawDurabilityBar(int x, int y) {
        Gui.drawRect(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BLACK);
        Gui.drawRect(x, y, x + BAR_WIDTH, y + 1, DURABILITY_BAR);
    }

    private static void drawIngot(GuiContainer gui, int x, int y) {
        GL11.glColor4f(1, 1, 1, 1);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationItemsTexture);
        gui.drawTexturedModelRectFromIcon(x + 1, y, Items.iron_ingot.getIconFromDamage(0), ICON_SIZE, ICON_SIZE);
    }
}
