package com.snellefiets.daylib.glass.client;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IChatComponent;

/** The language and the font of the game. */
final class GameLetters implements Page.Letters {

    private final FontRenderer font;

    GameLetters(FontRenderer font) {
        this.font = font;
    }

    @Override
    public String name(ItemStack subject) {
        return subject.getDisplayName();
    }

    @Override
    public String read(IChatComponent line) {
        return line.getFormattedText();
    }

    @Override
    public int width(String text) {
        return font.getStringWidth(text);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> wrap(String text, int width) {
        return font.listFormattedStringToWidth(text, width);
    }
}
