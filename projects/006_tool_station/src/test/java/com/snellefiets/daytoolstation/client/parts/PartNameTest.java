package com.snellefiets.daytoolstation.client.parts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PartNameTest {

    @Test
    void theMaterialIsGone() {
        assertEquals("Tough Rod", PartName.withoutMaterial("%%material Tough Rod"));
    }

    @Test
    void itCanStandAnywhere() {
        assertEquals("Barre renforcée", PartName.withoutMaterial("Barre renforcée %%material"));
        assertEquals("Mango de herramienta", PartName.withoutMaterial("Mango %%material de herramienta"));
    }

    @Test
    void aNameWithoutMaterialStays() {
        assertEquals("Bowstring", PartName.withoutMaterial("Bowstring"));
    }
}
