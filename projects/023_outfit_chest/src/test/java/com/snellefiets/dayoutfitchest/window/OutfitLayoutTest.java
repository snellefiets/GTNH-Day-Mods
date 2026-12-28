package com.snellefiets.dayoutfitchest.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.body.StoredItem;

/** Every item is where the player expects it, and nothing hides something else. */
class OutfitLayoutTest {

    private static StoredItem item(String place, int slot) {
        return new StoredItem(place, slot, null);
    }

    private static void add(List<StoredItem> items, String place, int slots) {
        for (int slot = 0; slot < slots; slot++) items.add(item(place, slot));
    }

    /** All slots of a player in GTNH 2.9.3, Aether included. */
    private static List<StoredItem> everything() {
        List<StoredItem> items = new ArrayList<>();
        add(items, "main", 37);
        add(items, "armor", 4);
        add(items, "tconstruct", 7);
        add(items, "knapsack", 27);
        add(items, "baubles", 20);
        add(items, "adventurebackpack", 1);
        add(items, "backpack", 1);
        add(items, "galacticraft", 10);
        add(items, "cosmeticarmor", 4);
        add(items, "aether", 8);
        return items;
    }

    private static void assertShown(Section section, int index, String place, int slot) {
        StoredItem item = item(place, slot);
        StoredItem[] cells = OutfitLayout.arrange(Collections.singletonList(item));
        assertSame(item, cells[section.cell(index)], place + " " + slot);
    }

    private static long shown(StoredItem[] cells) {
        return Arrays.stream(cells)
            .filter(Objects::nonNull)
            .distinct()
            .count();
    }

    @Test
    void everythingAPlayerCanCarryIsShownOnce() {
        List<StoredItem> items = everything();
        assertEquals(items.size(), shown(OutfitLayout.arrange(items)));
    }

    @Test
    void helmetIsOnTopAndBootsAreAtTheBottom() {
        assertShown(Section.ARMOR, 0, "armor", 3);
        assertShown(Section.ARMOR, 1, "armor", 2);
        assertShown(Section.ARMOR, 2, "armor", 1);
        assertShown(Section.ARMOR, 3, "armor", 0);
    }

    @Test
    void inventoryLooksLikeThatOfThePlayer() {
        assertShown(Section.HOTBAR, 0, "main", 0);
        assertShown(Section.HOTBAR, 8, "main", 8);
        assertShown(Section.INVENTORY, 0, "main", 9);
        assertShown(Section.INVENTORY, 26, "main", 35);
        assertShown(Section.OFF_HAND, 0, "main", 36);
    }

    @Test
    void gearIsNextToTheFigure() {
        assertShown(Section.GEAR, 0, "tconstruct", 0);
        assertShown(Section.GEAR, 1, "tconstruct", 1);
        assertShown(Section.GEAR, 2, "tconstruct", 3);
        assertShown(Section.GEAR, 3, "adventurebackpack", 0);
        assertShown(Section.GEAR, 4, "backpack", 0);
    }

    @Test
    void knapsackIsInFrontOfItsContents() {
        assertShown(Section.KNAPSACK, 0, "tconstruct", 2);
        assertShown(Section.KNAPSACK, 1, "knapsack", 0);
        assertShown(Section.KNAPSACK, 27, "knapsack", 26);
    }

    @Test
    void extrasHaveNoGapsAndKeepTheirOrder() {
        StoredItem heart = item("tconstruct", 6);
        StoredItem ring = item("baubles", 2);
        StoredItem unknown = item("a mod nobody knows", 400);
        StoredItem[] cells = OutfitLayout.arrange(Arrays.asList(heart, item("main", 3), ring, unknown));
        assertSame(heart, cells[Section.EXTRAS.cell(0)]);
        assertSame(ring, cells[Section.EXTRAS.cell(1)]);
        assertSame(unknown, cells[Section.EXTRAS.cell(2)]);
        assertNull(cells[Section.EXTRAS.cell(3)]);
    }

    @Test
    void secondOutfitOfAnOldWorldIsAmongTheExtras() {
        StoredItem newer = item("armor", 3);
        StoredItem older = item("armor", 3);
        StoredItem[] cells = OutfitLayout.arrange(Arrays.asList(newer, older));
        assertSame(newer, cells[Section.ARMOR.cell(0)]);
        assertSame(older, cells[Section.EXTRAS.cell(0)]);
    }

    @Test
    void whatDoesNotFitAnymoreHidesNothing() {
        List<StoredItem> twice = everything();
        twice.addAll(everything());
        StoredItem[] cells = OutfitLayout.arrange(twice);
        assertEquals(Section.CELLS, shown(cells));
        assertSame(twice.get(0), cells[Section.HOTBAR.cell(0)]);
    }

    @Test
    void sectionsDoNotOverlapInTheWindow() {
        List<Rectangle> areas = new ArrayList<>();
        for (Section section : Section.values()) {
            Rectangle area = new Rectangle(section.x, section.y, section.width(), section.height());
            for (Rectangle other : areas) assertFalse(area.intersects(other), section + " " + other);
            areas.add(area);
        }
    }
}
