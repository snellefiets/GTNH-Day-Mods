package com.snellefiets.dayblocklabels.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

class LabelContentTest {

    private final Item iron = new Item();
    private final Item copper = new Item();
    private final ItemStack original = new ItemStack(iron);
    private final LabelContent content = new LabelContent(
        "Metals",
        Arrays.asList(Arrays.asList(original, new ItemStack(copper)), Arrays.asList(new ItemStack(copper))));

    @Test
    void eachLabelKeepsItsIconsInOrder() {
        List<List<ItemStack>> icons = content.icons();
        assertEquals(2, icons.size());
        assertSame(iron, item(icons, 0, 0));
        assertSame(copper, item(icons, 0, 1));
        assertSame(copper, item(icons, 1, 0));
    }

    @Test
    void whoChangesTheAnswerChangesNothingElse() {
        ItemStack taken = content.icons()
            .get(0)
            .get(0);
        taken.stackSize = 40;
        content.icons()
            .clear();
        assertEquals(1, original.stackSize);
        assertEquals(
            1,
            content.icons()
                .get(0)
                .get(0).stackSize);
    }

    @Test
    void aLaterChangeOfTheLabelDoesNotChangeTheAnswer() {
        original.stackSize = 7;
        assertEquals(
            1,
            content.icons()
                .get(0)
                .get(0).stackSize);
    }

    @Test
    void withoutLabelsItIsEmpty() {
        assertEquals("", LabelContent.EMPTY.name());
        assertTrue(
            LabelContent.EMPTY.icons()
                .isEmpty());
    }

    private static Item item(List<List<ItemStack>> icons, int label, int index) {
        return icons.get(label)
            .get(index)
            .getItem();
    }
}
