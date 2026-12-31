package com.snellefiets.daycraftingstation.client.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class SumTextTest {

    @Test
    void standsBelowTheName() {
        List<String> lines = new ArrayList<>(Arrays.asList("Copper Ingot", "Cu"));
        SumText.addTo(lines, 12480);
        assertEquals("[Copper Ingot, \u00a77\u03a3 \u00a7f12,480, Cu]", lines.toString());
    }

    @Test
    void isThereOnlyOnceAlsoInOtherColors() {
        List<String> lines = new ArrayList<>(Arrays.asList("Copper Ingot", "\u00a77" + SumText.line(5) + "\u00a7r"));
        SumText.addTo(lines, 5);
        assertEquals(2, lines.size());
    }

    @Test
    void nothingWithoutAName() {
        List<String> lines = new ArrayList<>();
        SumText.addTo(lines, 5);
        assertEquals(0, lines.size());
    }
}
