package com.snellefiets.dayblocklabels.client;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;

import org.lwjgl.input.Keyboard;

import com.snellefiets.dayblocklabels.label.Inscription;
import com.snellefiets.dayblocklabels.label.InscriptionChange;

/** The part of the window that names the block. All coordinates are those of the screen. */
final class InscriptionPanel {

    static final int HEIGHT = 88;
    private static final int LEFT = 8;
    private static final int SECOND_COLUMN = 90;
    private static final int NAME_X = 36;
    private static final int NAME_Y = 2;
    private static final int CAPTIONS_Y = 18;
    private static final int COLUMNS_Y = 27;

    private final FontRenderer font;
    private final int left;
    private final int top;
    private final InscriptionAccess inscription;
    private final TextInput name;
    private final WordColumn textLabels;
    private final WordColumn tags;

    InscriptionPanel(FontRenderer font, int left, int top, InscriptionAccess inscription) {
        this.font = font;
        this.left = left;
        this.top = top;
        this.inscription = inscription;
        int nameWidth = SECOND_COLUMN + WordColumn.WIDTH - NAME_X;
        name = new TextInput(font, left + NAME_X, top + NAME_Y, nameWidth, Inscription.NAME_LENGTH);
        showSavedName();
        textLabels = new WordColumn(font, left + LEFT, top + COLUMNS_Y, inscription.textLabels());
        tags = new WordColumn(font, left + SECOND_COLUMN, top + COLUMNS_Y, inscription.tags());
    }

    private void showSavedName() {
        Inscription current = inscription.current();
        name.setText(current.name());
    }

    private List<TextInput> inputs() {
        return Arrays.asList(name, textLabels.input(), tags.input());
    }

    /** A word that was typed but not added yet is added now. */
    void stopTyping() {
        for (WordColumn column : Arrays.asList(textLabels, tags)) {
            if (column.isTyping()) column.addTyped();
        }
        inputs().forEach(TextInput::stopTyping);
    }

    void click(int mouseX, int mouseY) {
        TextInput clicked = null;
        for (TextInput input : inputs()) if (input.contains(mouseX, mouseY)) clicked = input;
        if (clicked == null || !clicked.isTyping()) stopTyping();
        if (clicked != null) {
            clicked.startTyping(mouseX);
            return;
        }
        textLabels.click(mouseX, mouseY);
        tags.click(mouseX, mouseY);
    }

    /** @return whether something is being typed, then nobody else may have the key */
    boolean key(char character, int code) {
        if (name.isTyping()) {
            typeName(character, code);
            return true;
        }
        for (WordColumn column : Arrays.asList(textLabels, tags)) {
            if (!column.isTyping()) continue;
            column.key(character, code);
            return true;
        }
        return false;
    }

    private void typeName(char character, int code) {
        if (code == Keyboard.KEY_RETURN || code == Keyboard.KEY_NUMPADENTER) {
            name.stopTyping();
            return;
        }
        String before = name.text();
        name.key(character, code);
        String after = name.text();
        if (!after.equals(before)) inscription.request(InscriptionChange.SET_NAME, after);
    }

    /** @return whether the mouse is over a list */
    boolean scroll(int mouseX, int mouseY, int rows) {
        for (WordColumn column : Arrays.asList(textLabels, tags)) {
            if (!column.contains(mouseX, mouseY)) continue;
            column.scroll(rows);
            return true;
        }
        return false;
    }

    void tick() {
        inputs().forEach(TextInput::blinkCursor);
        // Someone else may have the same window open
        if (!name.isTyping()) showSavedName();
    }

    void draw(int mouseX, int mouseY) {
        font.drawString(text("name"), left + LEFT, top + NAME_Y + 2, FlatButton.TEXT_COLOR);
        font.drawString(text("labels"), left + LEFT, top + CAPTIONS_Y, FlatButton.TEXT_COLOR);
        font.drawString(text("tags"), left + SECOND_COLUMN, top + CAPTIONS_Y, FlatButton.TEXT_COLOR);
        name.draw();
        textLabels.draw(mouseX, mouseY);
        tags.draw(mouseX, mouseY);
    }

    /** @return empty if the mouse is not on a word */
    List<String> tooltip(int mouseX, int mouseY) {
        for (WordColumn column : Arrays.asList(textLabels, tags)) {
            String word = column.wordAt(mouseX, mouseY);
            if (word != null) return Arrays.asList(column.shown(word), text("remove"));
        }
        return Collections.emptyList();
    }

    private static String text(String key) {
        return I18n.format("gui.dayblocklabels." + key);
    }
}
