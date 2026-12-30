package com.snellefiets.daylib.api.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.EntityLivingBase;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Draws a figure with what it wears and holds, next to the armor slots of the usual places. */
@SideOnly(Side.CLIENT)
public final class FigurePainter {

    private static final int BOX_X = 27;
    private static final int BOX_Y = 17;
    private static final int BOX_WIDTH = 70;
    private static final int BOX_HEIGHT = 90;
    private static final int PIXELS_PER_BLOCK = 38;
    private static final int FEET_Y = BOX_Y + BOX_HEIGHT - 9;
    private static final int EYES_Y = FEET_Y - 62;

    private FigurePainter() {}

    /**
     * The black box, and in it the figure, which looks at the mouse like the player in the inventory. Call it in the
     * background layer of the window.
     *
     * @param guiLeft where the window is on the screen
     */
    public static void draw(int guiLeft, int guiTop, int mouseX, int mouseY, EntityLivingBase figure) {
        BodyPainter.backdrop(guiLeft + BOX_X, guiTop + BOX_Y, BOX_WIDTH, BOX_HEIGHT);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int x = guiLeft + BOX_X + BOX_WIDTH / 2;
        // Without this the name of a player would stand above the figure
        GameSettings settings = Minecraft.getMinecraft().gameSettings;
        boolean hidden = settings.hideGUI;
        settings.hideGUI = true;
        try {
            GuiInventory
                .func_147046_a(x, guiTop + FEET_Y, PIXELS_PER_BLOCK, x - mouseX, guiTop + EYES_Y - mouseY, figure);
        } finally {
            settings.hideGUI = hidden;
        }
    }
}
