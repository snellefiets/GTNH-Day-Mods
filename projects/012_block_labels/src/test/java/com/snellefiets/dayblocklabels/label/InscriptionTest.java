package com.snellefiets.dayblocklabels.label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

class InscriptionTest {

    private final Inscription inscription = new Inscription();

    @Test
    void newOneIsEmpty() {
        assertTrue(inscription.isEmpty());
    }

    @Test
    void eachPartAloneMakesItNotEmpty() {
        for (InscriptionChange change : new InscriptionChange[] { InscriptionChange.SET_NAME,
            InscriptionChange.ADD_TEXT_LABEL, InscriptionChange.ADD_TAG }) {
            Inscription single = new Inscription();
            assertTrue(change.apply(single, "Armor"));
            assertFalse(single.isEmpty(), change.name());
        }
    }

    @Test
    void nameIsTrimmedAndCut() {
        inscription.setName("  Armor Chest ");
        assertEquals("Armor Chest", inscription.name());
        inscription.setName(repeat("x", 100));
        assertEquals(
            Inscription.NAME_LENGTH,
            inscription.name()
                .length());
    }

    @Test
    void sameNameIsNoChange() {
        assertTrue(inscription.setName("Third Floor"));
        assertFalse(inscription.setName("Third Floor "));
    }

    @Test
    void colorsAndControlCharactersAreDropped() {
        inscription.setName("\u00A7cRed\n\u007F Chest");
        assertEquals("cRed Chest", inscription.name());
    }

    @Test
    void wordsKeepTheirOrder() {
        inscription.addTextLabel("Storage");
        inscription.addTextLabel("Armor");
        assertEquals(Arrays.asList("Storage", "Armor"), inscription.textLabels());
    }

    @Test
    void sameWordIsNotAddedTwice() {
        assertTrue(inscription.addTextLabel("Storage"));
        assertFalse(inscription.addTextLabel("storage"));
        assertTrue(inscription.addTag("Storage"));
        assertEquals(
            1,
            inscription.textLabels()
                .size());
    }

    @Test
    void emptyWordsAreIgnored() {
        assertFalse(inscription.addTextLabel("  "));
        assertFalse(inscription.addTag(" # "));
        assertTrue(inscription.isEmpty());
    }

    @Test
    void tagLosesItsSignAndItsSpaces() {
        inscription.addTag("#tree farm ");
        assertEquals(Collections.singletonList("tree-farm"), inscription.tags());
    }

    @Test
    void notMoreWordsThanAllowed() {
        for (int i = 0; i < 100; i++) {
            inscription.addTextLabel("label " + i);
            inscription.addTag("tag " + i);
        }
        assertEquals(
            Inscription.MAX_WORDS,
            inscription.textLabels()
                .size());
        assertEquals(
            Inscription.MAX_WORDS,
            inscription.tags()
                .size());
    }

    @Test
    void longWordsAreCut() {
        inscription.addTextLabel(repeat("ab", 50));
        assertEquals(
            Inscription.WORD_LENGTH,
            inscription.textLabels()
                .get(0)
                .length());
    }

    @Test
    void removingTakesOnlyThisWord() {
        inscription.addTag("a");
        inscription.addTag("b");
        assertTrue(InscriptionChange.REMOVE_TAG.apply(inscription, "a"));
        assertFalse(InscriptionChange.REMOVE_TAG.apply(inscription, "a"));
        assertEquals(Collections.singletonList("b"), inscription.tags());
    }

    @Test
    void clearEmptiesEverything() {
        inscription.setName("Armor");
        inscription.addTextLabel("Storage");
        inscription.addTag("armor");
        assertTrue(InscriptionChange.CLEAR.apply(inscription, ""));
        assertTrue(inscription.isEmpty());
        assertFalse(InscriptionChange.CLEAR.apply(inscription, ""));
    }

    private static String repeat(String text, int times) {
        return String.join("", Collections.nCopies(times, text));
    }
}
