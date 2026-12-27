package com.snellefiets.daytoolstation.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

class MaterialWordTest {

    private static final List<String> IRON = Arrays.asList("ingotIron", "ingotAnyIron");
    private static final List<String> FLINT = Collections.singletonList("itemFlint");
    private static final List<String> LEATHER = Collections.emptyList();

    @Test
    void ingotsAreCalledIngots() {
        assertEquals(MaterialWord.INGOT, MaterialWord.of(Arrays.asList(IRON, IRON)));
    }

    @Test
    void everythingElseIsAPiece() {
        assertEquals(MaterialWord.PIECE, MaterialWord.of(Collections.singletonList(FLINT)));
        assertEquals(MaterialWord.PIECE, MaterialWord.of(Collections.singletonList(LEATHER)));
    }

    @Test
    void aMixtureIsCalledPieces() {
        assertEquals(MaterialWord.PIECE, MaterialWord.of(Arrays.asList(IRON, FLINT)));
    }
}
