package com.snellefiets.dayblocklabels.client;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

/** A flat button with a text or a picture. Minecraft's own buttons are nothing but border at this size. */
final class FlatButton extends GuiButton {

    static final int HEIGHT = 14;
    static final int FRAME = 0xFF373737;
    static final int FILL = 0xFFA0A0A0;
    static final int TEXT_COLOR = 0x404040;
    private static final int FILL_HOVERED = 0xFFC8D0F0;
    private static final int ICON_HOVERED = 0x40FFFFFF;
    private static final int SELECTED = 0xFF2FA83A;
    private static final int TEXT_Y = 3;

    private final Supplier<String> text;
    /** {@code null} on a button with a text. */
    private final IIcon icon;
    private BooleanSupplier selected = () -> false;
    private String explanation;

    FlatButton(int id, int x, int y, int width, Supplier<String> text) {
        super(id, x, y, width, HEIGHT, "");
        this.text = text;
        this.icon = null;
    }

    FlatButton(int id, int x, int y, int width, IIcon icon) {
        super(id, x, y, width, HEIGHT, "");
        this.text = null;
        this.icon = icon;
    }

    /** As long as this holds, the button has a green border. */
    FlatButton selectedIf(BooleanSupplier condition) {
        selected = condition;
        return this;
    }

    FlatButton explainedBy(String text) {
        explanation = text;
        return this;
    }

    /** @return what stands next to the mouse while it is on the button, {@code null} for nothing */
    String hoverText() {
        return func_146115_a() ? explanation : null;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        field_146123_n = mouseX >= xPosition && mouseY >= yPosition
            && mouseX < xPosition + width
            && mouseY < yPosition + height;
        boolean green = selected.getAsBoolean();
        drawRect(xPosition, yPosition, xPosition + width, yPosition + height, green ? SELECTED : FRAME);
        int border = green ? 2 : 1;
        if (icon == null) {
            drawText(mc, border);
        } else {
            drawIcon(mc, border);
        }
        GL11.glColor4f(1, 1, 1, 1);
    }

    private void drawText(Minecraft mc, int border) {
        fill(border, field_146123_n ? FILL_HOVERED : FILL);
        String shown = text.get();
        int x = xPosition + (width - mc.fontRenderer.getStringWidth(shown)) / 2;
        mc.fontRenderer.drawString(shown, x, yPosition + TEXT_Y, TEXT_COLOR);
    }

    private void drawIcon(Minecraft mc, int border) {
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        drawTexturedModelRectFromIcon(
            xPosition + border,
            yPosition + border,
            icon,
            width - 2 * border,
            height - 2 * border);
        if (field_146123_n) fill(border, ICON_HOVERED);
    }

    private void fill(int border, int color) {
        drawRect(
            xPosition + border,
            yPosition + border,
            xPosition + width - border,
            yPosition + height - border,
            color);
    }
}
