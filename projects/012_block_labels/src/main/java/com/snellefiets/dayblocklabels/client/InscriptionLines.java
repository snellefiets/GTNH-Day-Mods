package com.snellefiets.dayblocklabels.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

import com.snellefiets.dayblocklabels.label.Inscription;

/** Turns inscriptions into lines of text that are not too wide. Works without Minecraft classes. */
final class InscriptionLines {

    private static final String LABEL_SEPARATOR = ", ";
    private static final String TAG_SEPARATOR = " ";

    enum Kind {
        NAME,
        TEXT_LABELS,
        TAGS
    }

    static final class Line {

        final Kind kind;
        final String text;

        Line(Kind kind, String text) {
            this.kind = kind;
            this.text = text;
        }
    }

    private final ToIntFunction<String> width;
    private final int maxWidth;

    InscriptionLines(ToIntFunction<String> width, int maxWidth) {
        this.width = width;
        this.maxWidth = maxWidth;
    }

    /** First what each one is called, below it the labels and the tags. */
    List<Line> of(List<Inscription> inscriptions) {
        List<Line> lines = new ArrayList<>();
        for (Inscription inscription : inscriptions) {
            String name = inscription.name();
            if (!name.isEmpty()) lines.add(new Line(Kind.NAME, name));
            addWords(lines, Kind.TEXT_LABELS, inscription.textLabels(), LABEL_SEPARATOR);
            addWords(lines, Kind.TAGS, withSign(inscription.tags()), TAG_SEPARATOR);
        }
        return lines;
    }

    private void addWords(List<Line> lines, Kind kind, List<String> words, String separator) {
        String line = "";
        for (String word : words) {
            String longer = line.isEmpty() ? word : line + separator + word;
            if (line.isEmpty() || width.applyAsInt(longer) <= maxWidth) {
                line = longer;
                continue;
            }
            lines.add(new Line(kind, line));
            line = word;
        }
        if (!line.isEmpty()) lines.add(new Line(kind, line));
    }

    private static List<String> withSign(List<String> tags) {
        List<String> shown = new ArrayList<>();
        for (String tag : tags) shown.add(Inscription.TAG_SIGN + tag);
        return shown;
    }
}
