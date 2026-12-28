package com.snellefiets.daylib.glass.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daylib.api.Inspection;

/** Where every text and every picture goes, counted from the top left corner. Draws nothing. */
final class Page {

    static final int ICON = 16;
    private static final int LINE = 10;
    private static final int BESIDE_ICON = ICON + 4;
    private static final int GAP = 6;
    private static final int GAP_BETWEEN_MODS = 10;
    private static final int GAP_BETWEEN_COLUMNS = 8;

    private static final int NAME = 0xFFFFFF;
    private static final int TITLE = 0xE0B65A;
    private static final int TEXT = 0xDDDDDD;

    /** Everything about texts that only the running game can answer. */
    interface Letters {

        String name(ItemStack subject);

        /** Translated and with its colors. */
        String read(IChatComponent line);

        int width(String text);

        List<String> wrap(String text, int width);
    }

    static final class Text {

        final String text;
        final int x;
        final int y;
        final int color;

        private Text(String text, int x, int y, int color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }
    }

    static final class Picture {

        final ItemStack subject;
        final int y;

        private Picture(ItemStack subject, int y) {
            this.subject = subject;
            this.y = y;
        }
    }

    final List<Text> texts = new ArrayList<>();
    final List<Picture> pictures = new ArrayList<>();
    private final Letters letters;
    private final int widest;
    private int width;
    private int height;

    private Page(Letters letters, int widest) {
        this.letters = letters;
        this.widest = widest;
    }

    /** For the small box: only as wide as it has to be. */
    static Page brief(List<Inspection> inspections, Letters letters, int widest) {
        Page page = new Page(letters, widest);
        for (Inspection inspection : inspections) page.addBrief(inspection);
        return page;
    }

    /** For the report. */
    static Page report(List<Inspection> inspections, Letters letters, int widest) {
        Page page = new Page(letters, widest);
        for (Inspection inspection : inspections) page.addReport(inspection);
        return page;
    }

    int width() {
        return width;
    }

    int height() {
        return height;
    }

    private void addBrief(Inspection inspection) {
        int top = nextMod();
        pictures.add(new Picture(inspection.subject(), top));
        int y = write(letters.name(inspection.subject()), BESIDE_ICON, top, NAME);
        for (IChatComponent line : inspection.brief()) y = write(letters.read(line), BESIDE_ICON, y, TEXT);
        height = Math.max(y, top + ICON);
    }

    private void addReport(Inspection inspection) {
        int top = nextMod();
        pictures.add(new Picture(inspection.subject(), top));
        int y = write(letters.name(inspection.subject()), BESIDE_ICON, top + (ICON - LINE) / 2 + 1, NAME);
        y = Math.max(y, top + ICON);
        int column = titleColumn(inspection);
        for (Inspection.Section section : inspection.sections()) {
            if (section.lines()
                .isEmpty()) continue;
            y += GAP;
            write(letters.read(section.title()), 0, y, TITLE);
            for (IChatComponent line : section.lines()) y = write(letters.read(line), column, y, TEXT);
        }
        height = y;
    }

    /** The lines of all sections start at the same place. */
    private int titleColumn(Inspection inspection) {
        int column = 0;
        for (Inspection.Section section : inspection.sections()) {
            column = Math.max(column, letters.width(letters.read(section.title())));
        }
        return column + GAP_BETWEEN_COLUMNS;
    }

    private int nextMod() {
        return height == 0 ? 0 : height + GAP_BETWEEN_MODS;
    }

    /** @return where the next line goes */
    private int write(String text, int x, int y, int color) {
        for (String line : letters.wrap(text, widest - x)) {
            texts.add(new Text(line, x, y, color));
            width = Math.max(width, x + letters.width(line));
            y += LINE;
        }
        return y;
    }
}
