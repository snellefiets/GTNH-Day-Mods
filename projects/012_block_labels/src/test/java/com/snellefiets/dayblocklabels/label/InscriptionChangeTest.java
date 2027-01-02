package com.snellefiets.dayblocklabels.label;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class InscriptionChangeTest {

    /** The number is what the client sends. New changes may only be added at the end. */
    @Test
    void everyChangeKeepsItsNumber() {
        InscriptionChange[] expected = { InscriptionChange.SET_NAME, InscriptionChange.ADD_TEXT_LABEL,
            InscriptionChange.REMOVE_TEXT_LABEL, InscriptionChange.ADD_TAG, InscriptionChange.REMOVE_TAG,
            InscriptionChange.CLEAR };
        assertArrayEquals(expected, InscriptionChange.values());
    }
}
