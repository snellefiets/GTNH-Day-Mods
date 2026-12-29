package com.snellefiets.daycraftingstation.station;

import static com.snellefiets.daycraftingstation.station.Clicks.CLICK;
import static com.snellefiets.daycraftingstation.station.Clicks.LEFT;
import static com.snellefiets.daycraftingstation.station.Clicks.SHIFT_CLICK;
import static com.snellefiets.daycraftingstation.station.Stacks.cobblestone;
import static com.snellefiets.daycraftingstation.station.Stacks.contents;
import static com.snellefiets.daycraftingstation.station.Stacks.inventory;
import static com.snellefiets.daycraftingstation.station.Stacks.iron;
import static com.snellefiets.daycraftingstation.station.Stacks.shownItems;
import static com.snellefiets.daycraftingstation.station.Stacks.stick;
import static com.snellefiets.daycraftingstation.station.TestBench.INVENTORY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.storage.Choice;
import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.StationMemory;

/** One tab per chest, the main chest and what the station remembers of both. */
class TabTest {

    /** And everything goes into it. */
    @Test
    void singleChestShownCompletely() {
        TestBench p = new TestBench();
        TileEntityChest chest = p.chest(1, 0, 0);
        p.open();
        assertEquals(
            27,
            p.list()
                .size());
        p.give(9, iron(10));
        p.give(10, cobblestone(5));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[0: 10 minecraft:iron_ingot@0]", contents(chest));
        // From the crafting grid unknown items go into the chest too
        p.clickAndTick(INVENTORY + 1, LEFT, CLICK);
        p.clickAndTick(3, LEFT, CLICK);
        p.putBack();
        assertEquals("[0: 10 minecraft:iron_ingot@0, 1: 5 minecraft:cobblestone@0]", contents(chest));
        assertEquals(0, p.disagreements);
    }

    /** An empty chest, a half-full one and a double chest. */
    @Test
    void eachChestOnItsOwn() {
        TestBench p = new TestBench();
        TileEntityChest empty = p.chest(-1, 0, 0);
        TileEntityChest half = p.chest(1, 0, 0, iron(3), null, null, cobblestone(64), null, iron(9));
        p.chest(1, -1, -1, stick(1));
        p.chest(2, -1, -1, null, stick(2));
        p.open();
        assertEquals(3, p.storage.storageCount());
        assertEquals(
            "[0: 64 minecraft:cobblestone@0, 1: 9 minecraft:iron_ingot@0, 2: 3 minecraft:iron_ingot@0,"
                + " 3: 2 minecraft:stick@0, 4: 1 minecraft:stick@0]",
            shownItems(p));

        p.selectTabAndTick(p.storageAt(1, 0, 0));
        assertEquals(
            27,
            p.list()
                .size());
        assertEquals(contents(half), shownItems(p));
        // To a free place in the middle, with a stack from the neighboring tab
        p.clickAndTick(p.slotAt(3), LEFT, CLICK);
        p.selectTabAndTick(p.storageAt(-1, 0, 0));
        assertEquals("[]", shownItems(p));
        p.clickAndTick(p.slotAt(13), LEFT, CLICK);
        assertEquals("[13: 64 minecraft:cobblestone@0]", contents(empty));
        assertEquals(contents(empty), shownItems(p));
        // Shift + click also brings new items into the open chest
        p.give(9, new ItemStack(Items.diamond, 4));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[0: 4 minecraft:diamond@0, 13: 64 minecraft:cobblestone@0]", contents(empty));

        p.selectTabAndTick(p.storageAt(2, -1, -1));
        assertEquals(
            54,
            p.list()
                .size());
        assertEquals("[0: 1 minecraft:stick@0, 28: 2 minecraft:stick@0]", shownItems(p));
        // Back to all: sorted again, without a gap
        p.selectTabAndTick(CombinedStorage.NONE);
        assertEquals(
            "[64 minecraft:cobblestone@0, 4 minecraft:diamond@0, 9 minecraft:iron_ingot@0,"
                + " 3 minecraft:iron_ingot@0, 2 minecraft:stick@0, 1 minecraft:stick@0]",
            p.list()
                .toString());
        assertEquals(0, p.disagreements);
    }

    /** If the open chest is full, the rest stays in the inventory, even if there is room elsewhere. */
    @Test
    void openChestFull() {
        ItemStack[] full = new ItemStack[27];
        for (int i = 0; i < 27; i++) full[i] = iron(63);
        TestBench p = new TestBench();
        p.chest(1, 0, 0, full);
        TileEntityChest other = p.chest(-1, 0, 0, iron(1));
        p.open();
        p.selectTabAndTick(p.storageAt(1, 0, 0));
        p.selectMainChest(p.storageAt(-1, 0, 0));
        p.give(9, iron(64));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[37 minecraft:iron_ingot@0]", inventory(p));
        assertEquals("[0: 1 minecraft:iron_ingot@0]", contents(other));
        assertEquals(0, p.disagreements);
    }

    /** Known items go home, the rest into the main chest. It does not matter which tab is open. */
    @Test
    void mainChest() {
        TestBench p = new TestBench();
        TileEntityChest metal = p.chest(1, 0, 0, iron(1));
        TileEntityChest work = p.chest(-1, 0, 0);
        TileEntityChest third = p.chest(0, 1, 0, stick(1));
        p.open();
        p.give(9, iron(10));
        p.give(10, cobblestone(5));
        for (int i = 0; i < 2; i++) {
            p.clickAndTick(INVENTORY + i, LEFT, CLICK);
            p.clickAndTick(1 + i * 2, LEFT, CLICK);
        }
        // Without a main chest the cobblestone stays in the crafting grid
        p.putBack();
        assertEquals("[0: 11 minecraft:iron_ingot@0]", contents(metal));
        assertEquals(
            "5 minecraft:cobblestone@0",
            Stacks.text(
                p.onServer.getSlot(3)
                    .getStack()));
        p.selectMainChest(p.storageAt(-1, 0, 0));
        p.selectTabAndTick(p.storageAt(0, 1, 0));
        p.putBack();
        assertEquals("[0: 5 minecraft:cobblestone@0]", contents(work));
        // In the view of all chests shift + click also puts things there
        p.selectTabAndTick(CombinedStorage.NONE);
        p.give(9, new ItemStack(Items.diamond, 4));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[0: 5 minecraft:cobblestone@0, 1: 4 minecraft:diamond@0]", contents(work));
        assertEquals("[0: 1 minecraft:stick@0]", contents(third));
        // When deselected the old rule is back: unknown items stay
        p.selectMainChest(CombinedStorage.NONE);
        p.give(9, new ItemStack(Items.apple, 4));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[4 minecraft:apple@0]", inventory(p));
        assertEquals(0, p.disagreements);
    }

    /** A barrel as the open tab only takes its kind. The client cannot know that, but it does not hold anything up. */
    @Test
    void openBarrel() {
        TestBench p = new TestBench();
        TestBarrel barrel = p.barrel(1, 0, 0, 1, 640)
            .fill(0, cobblestone(1), 100);
        p.barrel(0, 0, 1, 1, 640);
        p.chest(-1, 0, 0);
        p.open();
        // The empty barrel has nothing to show
        assertEquals(2, p.storage.storageCount());
        p.selectTabAndTick(p.storageAt(1, 0, 0));
        p.give(9, iron(10));
        p.give(10, cobblestone(50));
        p.click(INVENTORY, LEFT, SHIFT_CLICK);
        p.click(INVENTORY + 1, LEFT, SHIFT_CLICK);
        p.tick();
        p.assertInSync();
        assertEquals("[10 minecraft:iron_ingot@0]", inventory(p));
        assertEquals(150, barrel.amount[0]);
        assertEquals(0, p.disagreements);
    }

    /** Also after death and with a new chest that comes first. */
    @Test
    void remembered() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0, iron(1));
        p.chest(1, 1, 1, stick(1));
        p.open();
        assertEquals(CombinedStorage.NONE, p.onClient.openTab());
        assertEquals(CombinedStorage.NONE, p.onClient.mainChest());
        p.selectTab(p.storageAt(1, 1, 1));
        p.selectMainChest(p.storageAt(1, 0, 0));
        p.chest(0, -1, 0);
        p.open();
        assertEquals(p.storageAt(1, 1, 1), p.onClient.openTab());
        assertEquals(p.storageAt(1, 0, 0), p.onClient.mainChest());
        assertEquals("[0: 1 minecraft:stick@0]", shownItems(p));
        // The remembered chest is missing for a while
        p.world.remove(TestBench.X + 1, TestBench.Y + 1, TestBench.Z + 1);
        p.open();
        assertEquals(CombinedStorage.NONE, p.onClient.openTab());
        assertEquals(p.storageAt(1, 0, 0), p.onClient.mainChest());
        p.chest(1, 1, 1);
        p.open();
        assertEquals(p.storageAt(1, 1, 1), p.onClient.openTab());
        // All together and no main chest are remembered too
        p.selectTab(CombinedStorage.NONE);
        p.selectMainChest(CombinedStorage.NONE);
        p.open();
        assertEquals(CombinedStorage.NONE, p.onClient.openTab());
        assertEquals(CombinedStorage.NONE, p.onClient.mainChest());
        // It is stored where it survives death
        assertTrue(
            p.server.getEntityData()
                .getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG)
                .hasKey("daycraftingstation"));
    }

    /** More than 64 stations: the one unchanged for the longest time is forgotten. */
    @Test
    void atMostSixtyFour() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0);
        p.chest(0, 1, 1);
        p.open();
        p.selectMainChest(p.storageAt(0, 1, 1));
        CombinedStorage.Part part = p.storage.layout.parts[0];
        for (int i = 0; i < 63; i++) StationMemory.remember(p.server, 100 + i, 5, 5, Choice.OPEN_TAB, part);
        p.open();
        assertEquals(p.storageAt(0, 1, 1), p.onClient.mainChest());
        StationMemory.remember(p.server, 200, 5, 5, Choice.OPEN_TAB, part);
        p.open();
        assertEquals(CombinedStorage.NONE, p.onClient.mainChest());
    }

    /** After a disagreement the server also discards the tab. What the player sees still counts afterwards. */
    @Test
    void lostTab() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0, iron(1));
        TileEntityChest empty = p.chest(-1, 0, 0);
        p.open();
        p.slow = true;
        // The stack is already gone on the server when the click arrives
        p.storage.setInventorySlotContents(0, null);
        p.click(TestBench.LIST, LEFT, CLICK);
        p.selectTab(p.storageAt(-1, 0, 0));
        p.selectMainChest(p.storageAt(-1, 0, 0));
        p.arriveOnServer(9);
        assertEquals(1, p.disagreements);
        assertEquals(CombinedStorage.NONE, p.onServer.openTab());
        p.slow = false;
        for (int i = 0; i < 3; i++) p.tick();
        p.assertInSync();
        assertEquals(p.storageAt(-1, 0, 0), p.onServer.openTab());
        assertEquals(p.storageAt(-1, 0, 0), p.onServer.mainChest());
        p.give(9, cobblestone(2));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[0: 2 minecraft:cobblestone@0]", contents(empty));
    }

    /** The server does not believe any number from the client that does not exist. */
    @Test
    void wrongNumbers() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0);
        p.chest(-1, 0, 0);
        p.open();
        for (int code = Byte.MIN_VALUE; code <= Byte.MAX_VALUE; code++) p.onServer.enchantItem(p.server, code);
        assertTrue(p.onServer.openTab() < 2 && p.onServer.mainChest() < 2);
    }
}
