package com.snellefiets.dayblocklabels.label;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What a label calls its block: a name, labels and tags. In the code such a label is a text label, so that nobody takes
 * it for the one on the block. A word is either of them, a text label or a tag.
 */
public final class Inscription {

    public static final int NAME_LENGTH = 40;
    public static final int WORD_LENGTH = 24;
    public static final int MAX_WORDS = 16;
    public static final String TAG_SIGN = "#";

    /** Minecraft reads the character after it as a color. */
    private static final char FORMATTING = '\u00A7';
    private static final char DELETE = 127;

    private final List<String> textLabels = new ArrayList<>();
    private final List<String> tags = new ArrayList<>();
    private String name = "";

    /** Empty if there is none. */
    public String name() {
        return name;
    }

    public List<String> textLabels() {
        return Collections.unmodifiableList(textLabels);
    }

    /** Without the sign in front. */
    public List<String> tags() {
        return Collections.unmodifiableList(tags);
    }

    public boolean isEmpty() {
        return name.isEmpty() && textLabels.isEmpty() && tags.isEmpty();
    }

    /** @return whether something changed, like all the others below */
    boolean setName(String text) {
        String cleaned = clean(text, NAME_LENGTH);
        if (cleaned.equals(name)) return false;
        name = cleaned;
        return true;
    }

    boolean addTextLabel(String text) {
        return add(textLabels, clean(text, WORD_LENGTH));
    }

    boolean addTag(String text) {
        return add(tags, cleanTag(text));
    }

    boolean removeTextLabel(String textLabel) {
        return textLabels.remove(textLabel);
    }

    boolean removeTag(String tag) {
        return tags.remove(tag);
    }

    boolean clear() {
        if (isEmpty()) return false;
        name = "";
        textLabels.clear();
        tags.clear();
        return true;
    }

    private static boolean add(List<String> words, String word) {
        if (word.isEmpty() || words.size() >= MAX_WORDS) return false;
        for (String existing : words) if (existing.equalsIgnoreCase(word)) return false;
        return words.add(word);
    }

    private static String cleanTag(String text) {
        String withoutSign = text.replace(TAG_SIGN, "")
            .trim()
            .replace(' ', '-');
        return clean(withoutSign, WORD_LENGTH);
    }

    private static String clean(String text, int length) {
        StringBuilder printable = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= ' ' && c != DELETE && c != FORMATTING) printable.append(c);
        }
        String trimmed = printable.toString()
            .trim();
        return trimmed.length() <= length ? trimmed
            : trimmed.substring(0, length)
                .trim();
    }
}
