package com.snellefiets.daycraftingstation.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

class MarksTest {

    private final ItemStack iron = new ItemStack(new Item());
    private final ItemStack copper = new ItemStack(new Item());

    @Test
    void eachIconIsThereOnce() {
        Marks marks = new Marks("", Arrays.asList(Arrays.asList(iron, copper), Arrays.asList(copper.copy())));
        assertEquals(Arrays.asList(iron, copper), marks.icons());
    }

    @Test
    void theTabShowsTheFirstMarkerThatHasIcons() {
        Marks marks = new Marks("", Arrays.asList(Collections.emptyList(), Arrays.asList(copper), Arrays.asList(iron)));
        assertEquals(Arrays.asList(copper), marks.iconsOfFirst());
    }

    @Test
    void withoutMarkersThereIsNothing() {
        assertEquals("", Marks.NONE.name);
        assertTrue(
            Marks.NONE.icons()
                .isEmpty());
        assertTrue(
            Marks.NONE.iconsOfFirst()
                .isEmpty());
    }
}
