package com.snellefiets.dayblocklabels.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.dayblocklabels.label.Inscription;
import com.snellefiets.dayblocklabels.label.InscriptionBuilder;

class InscriptionLinesTest {

    /** Every character is one pixel wide here. */
    private final InscriptionLines lines = new InscriptionLines(String::length, 20);

    @Test
    void nameThenLabelsThenTags() {
        Inscription armor = new InscriptionBuilder().name("Armor Chest")
            .textLabels("Storage", "Iron")
            .tags("armor", "base")
            .build();
        assertEquals(Arrays.asList("NAME Armor Chest", "TEXT_LABELS Storage, Iron", "TAGS #armor #base"), shown(armor));
    }

    @Test
    void missingPartsLeaveNoEmptyLine() {
        assertEquals(
            Collections.singletonList("TAGS #armor"),
            shown(
                new InscriptionBuilder().tags("armor")
                    .build()));
    }

    @Test
    void tooManyWordsBreakIntoSeveralLines() {
        Inscription many = new InscriptionBuilder().textLabels("0123456789", "0123456", "abc", "def")
            .build();
        assertEquals(Arrays.asList("TEXT_LABELS 0123456789, 0123456", "TEXT_LABELS abc, def"), shown(many, 19));
    }

    @Test
    void wordWiderThanTheLineStandsAlone() {
        Inscription wide = new InscriptionBuilder().textLabels("abc", "a word that is too wide", "def")
            .build();
        assertEquals(
            Arrays.asList("TEXT_LABELS abc", "TEXT_LABELS a word that is too wide", "TEXT_LABELS def"),
            shown(wide));
    }

    @Test
    void severalInscriptionsStandBelowEachOther() {
        Inscription first = new InscriptionBuilder().name("A")
            .build();
        Inscription second = new InscriptionBuilder().name("B")
            .build();
        assertEquals(Arrays.asList("NAME A", "NAME B"), describe(lines.of(Arrays.asList(first, second))));
    }

    private List<String> shown(Inscription inscription) {
        return describe(lines.of(Collections.singletonList(inscription)));
    }

    private static List<String> shown(Inscription inscription, int width) {
        return describe(new InscriptionLines(String::length, width).of(Collections.singletonList(inscription)));
    }

    private static List<String> describe(List<InscriptionLines.Line> lines) {
        List<String> all = new ArrayList<>();
        for (InscriptionLines.Line line : lines) all.add(line.kind + " " + line.text);
        return all;
    }
}
