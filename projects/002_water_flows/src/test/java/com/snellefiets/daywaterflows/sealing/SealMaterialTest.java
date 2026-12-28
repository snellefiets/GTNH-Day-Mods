package com.snellefiets.daywaterflows.sealing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SealMaterialTest {

    private static final int SEA_LEVEL = 63;

    @Test
    void deepDownItIsStoneEverywhere() {
        assertEquals(SealMaterial.STONE, SealMaterial.of(58, SEA_LEVEL, () -> true));
        assertEquals(SealMaterial.STONE, SealMaterial.of(58, SEA_LEVEL, () -> false));
    }

    @Test
    void aboveItDependsOnTheBiome() {
        assertEquals(SealMaterial.SANDSTONE, SealMaterial.of(59, SEA_LEVEL, () -> true));
        assertEquals(SealMaterial.DIRT, SealMaterial.of(59, SEA_LEVEL, () -> false));
    }
}
