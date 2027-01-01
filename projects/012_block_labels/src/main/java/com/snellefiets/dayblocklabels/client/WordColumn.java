package com.snellefiets.dayblocklabels.client;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import org.lwjgl.input.Keyboard;

import com.snellefiets.dayblocklabels.label.Inscription;

/** One column of words: an input at the top, below it the words that are there. A click on one removes it. */
final class WordColumn {

    static final int WIDTH = 78;
    static final int ROWS = 4;
    static final int ROW_SPACING = 11;
    static final int LIST_Y = TextInput.HEIGHT + 2;
    private static final int ROW_HEIGHT = 10;
    private static final int ADD_WIDTH = TextInput.HEIGHT;
    private static final int SCROLLBAR_WIDTH = 3;
    private static final int TEXT_PADDING = 2;
    private static final int ROW_FILL = 0xFFDCDCDC;
    private static final int ROW_HOVERED = 0xFFE07070;
    private static final int SCROLLBAR = 0xFF707070;
    private static final String CUT = "...";

    private final FontRenderer font;
    private final int x;
    private final int y;
    private final InscriptionAccess.WordList words;
    private final TextInput input;
    private final ScrolledRows rows = new ScrolledRows(ROWS, ROW_SPACING, ROW_HEIGHT);

    WordColumn(FontRenderer font, int x, int y, InscriptionAccess.WordList words) {
        this.font = font;
        this.x = x;
        this.y = y;
        this.words = words;
        input = new TextInput(font, x, y, WIDTH - ADD_WIDTH - 1, Inscription.WORD_LENGTH + words.sign.length());
    }

    TextInput input() {
        return input;
    }

    boolean isTyping() {
        return input.isTyping();
    }

    boolean contains(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + WIDTH && mouseY >= y && mouseY < y + LIST_Y + ROWS * ROW_SPACING;
    }

    /** Adds what was typed. The input stays ready for the next word. */
    void addTyped() {
        String typed = input.text()
            .trim();
        if (!typed.isEmpty()) words.add(typed);
        input.setText("");
    }

    void click(int mouseX, int mouseY) {
        if (isOnAdd(mouseX, mouseY)) {
            addTyped();
            return;
        }
        String word = wordAt(mouseX, mouseY);
        if (word != null) words.remove(word);
    }

    void key(char character, int code) {
        if (code == Keyboard.KEY_RETURN || code == Keyboard.KEY_NUMPADENTER) {
            addTyped();
        } else {
            input.key(character, code);
        }
    }

    /** @param by this many rows, negative scrolls up */
    void scroll(int by) {
        rows.scroll(by, count());
    }

    private int count() {
        List<String> all = words.all();
        return all.size();
    }

    /** @return {@code null} if there is none */
    String wordAt(int mouseX, int mouseY) {
        if (mouseX < x || mouseX >= x + rowWidth()) return null;
        List<String> all = words.all();
        int row = rows.at(mouseY - y - LIST_Y, all.size());
        return row == ScrolledRows.NONE ? null : all.get(row);
    }

    String shown(String word) {
        return words.sign + word;
    }

    void draw(int mouseX, int mouseY) {
        rows.keepInRange(count());
        input.draw();
        drawAdd(isOnAdd(mouseX, mouseY));
        List<String> all = words.all();
        String hovered = wordAt(mouseX, mouseY);
        for (int row = 0; row < ROWS && rows.first() + row < all.size(); row++) {
            String word = all.get(rows.first() + row);
            drawWord(word, y + LIST_Y + row * ROW_SPACING, word.equals(hovered));
        }
        if (rows.isTooLong(all.size())) drawScrollbar(all.size());
    }

    private boolean isOnAdd(int mouseX, int mouseY) {
        return mouseX >= x + WIDTH - ADD_WIDTH && mouseX < x + WIDTH && mouseY >= y && mouseY < y + TextInput.HEIGHT;
    }

    private void drawAdd(boolean hovered) {
        int left = x + WIDTH - ADD_WIDTH;
        Gui.drawRect(left, y, x + WIDTH, y + TextInput.HEIGHT, FlatButton.FRAME);
        int fill = hovered ? ROW_FILL : FlatButton.FILL;
        Gui.drawRect(left + 1, y + 1, x + WIDTH - 1, y + TextInput.HEIGHT - 1, fill);
        font.drawString("+", left + 4, y + 2, FlatButton.TEXT_COLOR);
    }

    private void drawWord(String word, int top, boolean hovered) {
        Gui.drawRect(x, top, x + rowWidth(), top + ROW_HEIGHT, hovered ? ROW_HOVERED : ROW_FILL);
        font.drawString(cut(shown(word)), x + TEXT_PADDING, top + 1, FlatButton.TEXT_COLOR);
    }

    private String cut(String text) {
        int room = rowWidth() - 2 * TEXT_PADDING;
        if (font.getStringWidth(text) <= room) return text;
        return font.trimStringToWidth(text, room - font.getStringWidth(CUT)) + CUT;
    }

    private void drawScrollbar(int count) {
        int top = y + LIST_Y + rows.barTop(count);
        Gui.drawRect(x + WIDTH - SCROLLBAR_WIDTH, top, x + WIDTH, top + rows.barHeight(count), SCROLLBAR);
    }

    private int rowWidth() {
        return rows.isTooLong(count()) ? WIDTH - SCROLLBAR_WIDTH - 1 : WIDTH;
    }
}
