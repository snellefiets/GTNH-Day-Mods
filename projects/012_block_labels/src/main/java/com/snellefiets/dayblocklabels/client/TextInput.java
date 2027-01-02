package com.snellefiets.dayblocklabels.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;

import org.lwjgl.input.Keyboard;

/** One line to type in. It never takes keys until someone clicks it. */
final class TextInput {

    static final int HEIGHT = 12;
    private static final int PADDING = 3;
    private static final int TEXT_Y = 2;
    private static final int BACKGROUND = 0xFF000000;
    private static final int BORDER = 0xFF373737;
    private static final int BORDER_TYPING = 0xFFFFFFFF;

    private final int x;
    private final int y;
    private final int width;
    private final GuiTextField field;

    TextInput(FontRenderer font, int x, int y, int width, int maxLength) {
        this.x = x;
        this.y = y;
        this.width = width;
        field = new GuiTextField(font, x + PADDING, y + TEXT_Y, width - 2 * PADDING, HEIGHT - 2 * TEXT_Y);
        field.setMaxStringLength(maxLength);
        field.setEnableBackgroundDrawing(false);
    }

    String text() {
        return field.getText();
    }

    void setText(String text) {
        field.setText(text);
    }

    boolean isTyping() {
        return field.isFocused();
    }

    boolean contains(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + HEIGHT;
    }

    /** From now on it gets the keys, and one that is held down repeats. */
    void startTyping(int mouseX) {
        Keyboard.enableRepeatEvents(true);
        field.setFocused(true);
        // The border belongs to it as well, the field itself does not know that
        int inside = Math.max(x + PADDING, Math.min(mouseX, x + width - PADDING - 1));
        field.mouseClicked(inside, y + HEIGHT / 2, 0);
    }

    void stopTyping() {
        if (!isTyping()) return;
        Keyboard.enableRepeatEvents(false);
        field.setFocused(false);
    }

    void key(char character, int code) {
        field.textboxKeyTyped(character, code);
    }

    void blinkCursor() {
        field.updateCursorCounter();
    }

    void draw() {
        Gui.drawRect(x, y, x + width, y + HEIGHT, isTyping() ? BORDER_TYPING : BORDER);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + HEIGHT - 1, BACKGROUND);
        field.drawTextBox();
    }
}
