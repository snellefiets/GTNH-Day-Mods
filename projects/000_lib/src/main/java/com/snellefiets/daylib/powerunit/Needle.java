package com.snellefiets.daylib.powerunit;

import java.util.function.DoubleSupplier;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.screen.viewport.GuiContext;
import com.cleanroommc.modularui.theme.WidgetTheme;
import com.cleanroommc.modularui.utils.GlStateManager;
import com.snellefiets.daylib.DayLib;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The needle of the pressure gauge. Angles are clockwise, 0 degrees points right: empty is bottom left, half full is
 * top, full is bottom right.
 */
final class Needle implements IDrawable {

    private static final float DEGREES_EMPTY = 135.0F;
    private static final float DEGREES_TO_FULL = 270.0F;

    /** The pivot on the pressure gauge. */
    private static final int CENTER_X = 27;
    private static final int CENTER_Y = 21;

    /** In the picture the needle points right. Its pivot is 4 pixels from the left edge, at half the height. */
    private static final int WIDTH = 18;
    private static final int HEIGHT = 4;
    private static final int PIVOT = 4;
    private static final UITexture PICTURE = UITexture.fullImage(DayLib.MOD_ID, "gui/needle");

    private final DoubleSupplier fillLevel;
    private double position = Double.NaN;

    /** @param fillLevel 0 is empty, 1 is full */
    Needle(DoubleSupplier fillLevel) {
        this.fillLevel = fillLevel;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void draw(GuiContext context, int x, int y, int width, int height, WidgetTheme theme) {
        double target = Math.max(0, Math.min(1, fillLevel.getAsDouble()));
        // Half the way each frame, like the needle of GregTech. That way it does not jump
        position = Double.isNaN(position) ? target : (position + target) / 2;
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) (x + CENTER_X), (float) (y + CENTER_Y), 0.0F);
        GlStateManager.rotate((float) (DEGREES_EMPTY + DEGREES_TO_FULL * position), 0.0F, 0.0F, 1.0F);
        PICTURE.draw(context, -PIVOT, -HEIGHT / 2, WIDTH, HEIGHT, theme);
        GlStateManager.popMatrix();
    }
}
