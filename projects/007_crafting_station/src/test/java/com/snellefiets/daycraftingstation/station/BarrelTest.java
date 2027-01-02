package com.snellefiets.daycraftingstation.station;

import static com.snellefiets.daycraftingstation.station.Clicks.CLICK;
import static com.snellefiets.daycraftingstation.station.Clicks.LEFT;
import static com.snellefiets.daycraftingstation.station.Clicks.NUMBER_KEY;
import static com.snellefiets.daycraftingstation.station.Clicks.RIGHT;
import static com.snellefiets.daycraftingstation.station.Clicks.SHIFT_CLICK;
import static com.snellefiets.daycraftingstation.station.Stacks.cobblestone;
import static com.snellefiets.daycraftingstation.station.Stacks.inventory;
import static com.snellefiets.daycraftingstation.station.Stacks.iron;
import static com.snellefiets.daycraftingstation.station.TestBench.INVENTORY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.storage.Pile;
import com.snellefiets.daycraftingstation.storage.StorageMirror;

/** Drawers and barrels: they only show one stack at a time and hold much more. */
class BarrelTest {

    @Test
    void barrel() {
        TestBench p = new TestBench();
        TestBarrel barrel = p.barrel(1, 1, 1, 1, 640)
            .fill(0, cobblestone(1), 500);
        p.open();
        assertEquals(
            "[64 minecraft:cobblestone@0]",
            p.list()
                .toString());
        int slot = TestBench.LIST;
        p.clickAndTick(slot, LEFT, SHIFT_CLICK);
        assertEquals("[64 minecraft:cobblestone@0]", inventory(p));
        assertEquals(436, barrel.amount[0]);
        // Take everything at once, distribute three, put the rest back: this is how the plus in NEI works
        p.click(slot, LEFT, CLICK);
        for (int i = 1; i <= 3; i++) p.click(i, RIGHT, CLICK);
        p.click(slot, LEFT, CLICK);
        p.tick();
        p.assertInSync();
        assertNull(p.server.inventory.getItemStack());
        assertEquals(433, barrel.amount[0]);
        p.putBack();
        assertEquals(436, barrel.amount[0]);
        // A number key fetches one stack and does not take the next one along
        p.clickAndTick(slot, 5, NUMBER_KEY);
        assertEquals(372, barrel.amount[0]);
        assertEquals(0, p.disagreements);
    }

    /** Almost full: the invented stack at the input is nowhere to be seen, and what does not fit stays. */
    @Test
    void almostFullBarrel() {
        TestBench p = new TestBench();
        TestBarrel barrel = p.barrel(1, 0, 0, 1, 640)
            .fill(0, cobblestone(1), 610);
        p.open();
        assertEquals(
            "[64 minecraft:cobblestone@0]",
            p.list()
                .toString());
        p.give(9, cobblestone(50));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals(640, barrel.amount[0]);
        assertEquals("[20 minecraft:cobblestone@0]", inventory(p));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[20 minecraft:cobblestone@0]", inventory(p));
    }

    /** Four compartments, the first one is empty: cobblestone belongs into the third. */
    @Test
    void drawerWithEmptyCompartment() {
        TestBench p = new TestBench();
        TestBarrel drawer = p.barrel(0, 0, 1, 4, 640)
            .fill(1, iron(1), 10)
            .fill(2, cobblestone(1), 10);
        p.open();
        p.give(9, cobblestone(50));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals(60, drawer.amount[2]);
        assertEquals(0, drawer.amount[0]);
    }

    /** A single stack is all the window shows of it. */
    @Test
    void reportsEverythingAndOnlyWhenItChanges() {
        TestBench p = new TestBench();
        TestBarrel barrel = p.barrel(1, 1, 1, 2, 640)
            .fill(0, cobblestone(1), 500);
        p.barrel(-1, 0, 0, 1, 640);
        p.chest(1, 0, 0, iron(5));
        p.open();
        List<String> reports = new ArrayList<>();
        p.storage.reportBulkContents(piles -> {
            List<String> report = new ArrayList<>();
            for (Pile pile : piles) report.add(pile.amount + " " + Stacks.name(pile.item));
            reports.add(report.toString());
        });
        for (int i = 0; i < 25; i++) p.storage.refill();
        assertEquals("[[64 minecraft:cobblestone@0]]", reports.toString());
        barrel.fill(1, iron(1), 3);
        for (int i = 0; i < 25; i++) p.storage.refill();
        assertEquals("[64 minecraft:cobblestone@0, 3 minecraft:iron_ingot@0]", reports.get(1));
        assertEquals(2, reports.size());
    }

    @Test
    void clientCountsWhatTheServerReports() {
        TestBench p = new TestBench();
        p.barrel(1, 1, 1, 1, 640)
            .fill(0, cobblestone(1), 500);
        p.chest(1, 0, 0, iron(5));
        p.open();
        assertEquals("[64, 5]", amounts(p));
        ((StorageMirror) p.onClient.storage).setBulkContents(Collections.singletonList(new Pile(cobblestone(1), 500)));
        assertEquals("[5, 500]", amounts(p));
    }

    private static String amounts(TestBench p) {
        List<Long> amounts = new ArrayList<>();
        ((StorageMirror) p.onClient.storage).forEachPile(pile -> amounts.add(pile.amount));
        return amounts.toString();
    }
}
