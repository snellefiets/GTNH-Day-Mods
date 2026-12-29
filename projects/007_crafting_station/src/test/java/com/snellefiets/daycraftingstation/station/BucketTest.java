package com.snellefiets.daycraftingstation.station;

import static com.snellefiets.daycraftingstation.station.Clicks.CLICK;
import static com.snellefiets.daycraftingstation.station.Clicks.DROP;
import static com.snellefiets.daycraftingstation.station.Clicks.LEFT;
import static com.snellefiets.daycraftingstation.station.Clicks.NUMBER_KEY;
import static com.snellefiets.daycraftingstation.station.Clicks.RIGHT;
import static com.snellefiets.daycraftingstation.station.Clicks.SHIFT_CLICK;
import static com.snellefiets.daycraftingstation.station.TestBench.INVENTORY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;

import org.junit.jupiter.api.Test;

/** Full buckets pile up in the crafting grid and nowhere else. */
class BucketTest {

    private static final int CORNER = 1;
    private static final int[] CORNERS = { 1, 3, 7, 9 };
    private static final int[] SIDES = { 2, 4, 6, 8 };
    /** The first slot of the hotbar in the window. */
    private static final int HOTBAR = 37;

    private static ItemStack bucket() {
        return new ItemStack(Items.water_bucket);
    }

    /** Puts that many buckets on the slot, one after another like a player. */
    private static void pile(TestBench p, int target, int amount) {
        for (int i = 0; i < amount; i++) {
            p.give(9, bucket());
            p.clickAndTick(INVENTORY, LEFT, CLICK);
            p.clickAndTick(target, LEFT, CLICK);
            if (p.server.inventory.getItemStack() != null) p.clickAndTick(INVENTORY, LEFT, CLICK);
        }
        p.server.inventory.setInventorySlotContents(9, null);
        p.tick();
    }

    private static TestBench withRecipe(TestBench p, int rounds) {
        for (int corner : CORNERS) pile(p, corner, rounds);
        for (int side : SIDES) {
            p.give(9, new ItemStack(Items.clay_ball, rounds));
            p.clickAndTick(INVENTORY, LEFT, CLICK);
            p.clickAndTick(side, LEFT, CLICK);
        }
        return p;
    }

    private static String grid(TestBench p, int slot) {
        return Stacks.text(
            p.onServer.getSlot(slot)
                .getStack());
    }

    private static String held(TestBench p) {
        return Stacks.text(p.server.inventory.getItemStack());
    }

    private static int amount(TestBench p, Item item) {
        return p.takeInventory()
            .getOrDefault(Stacks.name(new ItemStack(item)), 0);
    }

    private static int inInventory(TestBench p, Item item) {
        int amount = 0;
        for (ItemStack stack : p.server.inventory.mainInventory) {
            if (stack == null || stack.getItem() != item) continue;
            assertTrue(stack.stackSize <= stack.getMaxStackSize());
            amount += stack.stackSize;
        }
        return amount;
    }

    private static void fillInventory(TestBench p) {
        for (int i = 0; i < 36; i++) {
            if (p.server.inventory.mainInventory[i] == null) {
                p.server.inventory.setInventorySlotContents(i, new ItemStack(Items.iron_pickaxe));
            }
        }
        p.tick();
    }

    @Test
    void onlyFullContainersThatDoNotStackPileUp() {
        // Loads the items
        new TestBench();
        assertTrue(LiquidContainers.mayPileUp(bucket()));
        assertTrue(LiquidContainers.mayPileUp(new ItemStack(Items.lava_bucket)));
        assertFalse(LiquidContainers.mayPileUp(new ItemStack(Items.bucket)));
        assertFalse(LiquidContainers.mayPileUp(new ItemStack(Items.iron_pickaxe)));
        assertFalse(LiquidContainers.mayPileUp(new ItemStack(Blocks.cobblestone)));
        assertFalse(LiquidContainers.mayPileUp(null));
    }

    @Test
    void sixteenInOneSlotAndNoMore() {
        TestBench p = new TestBench().open();
        pile(p, CORNER, 18);
        assertEquals("16 minecraft:water_bucket@0", grid(p, CORNER));
    }

    @Test
    void theHandGetsOnlyOne() {
        for (int mouseButton : new int[] { LEFT, RIGHT }) {
            TestBench p = new TestBench().open();
            pile(p, CORNER, 5);
            p.clickAndTick(CORNER, mouseButton, CLICK);
            assertEquals("1 minecraft:water_bucket@0", held(p));
            assertEquals("4 minecraft:water_bucket@0", grid(p, CORNER));
            p.clickAndTick(CORNER, mouseButton, CLICK);
            assertEquals("nothing", held(p));
            assertEquals("5 minecraft:water_bucket@0", grid(p, CORNER));
        }
    }

    @Test
    void aSingleBucketIsSwappedAPileIsNot() {
        TestBench p = new TestBench().open();
        pile(p, CORNER, 1);
        p.give(9, new ItemStack(Items.clay_ball, 7));
        p.clickAndTick(INVENTORY, LEFT, CLICK);
        p.clickAndTick(CORNER, LEFT, CLICK);
        assertEquals("1 minecraft:water_bucket@0", held(p));
        assertEquals("7 minecraft:clay_ball@0", grid(p, CORNER));

        p = new TestBench().open();
        pile(p, CORNER, 2);
        p.give(9, new ItemStack(Items.clay_ball, 7));
        p.clickAndTick(INVENTORY, LEFT, CLICK);
        p.clickAndTick(CORNER, LEFT, CLICK);
        assertEquals("7 minecraft:clay_ball@0", held(p));
        assertEquals("2 minecraft:water_bucket@0", grid(p, CORNER));
    }

    @Test
    void numberKeyAndDropTakeOne() {
        TestBench p = new TestBench().open();
        pile(p, CORNER, 5);
        p.clickAndTick(CORNER, 0, NUMBER_KEY);
        assertEquals("1 minecraft:water_bucket@0", grid(p, HOTBAR));
        p.clickAndTick(CORNER, 1, DROP);
        assertEquals("3 minecraft:water_bucket@0", grid(p, CORNER));
        assertEquals(1, p.server.thrownAway.get(0).stackSize);
    }

    @Test
    void shiftClickSpreadsThePile() {
        TestBench p = new TestBench().open();
        pile(p, CORNER, 7);
        p.clickAndTick(CORNER, LEFT, SHIFT_CLICK);
        assertEquals("nothing", grid(p, CORNER));
        assertEquals(7, inInventory(p, Items.water_bucket));
    }

    @Test
    void theClearButtonOfAnotherModSpreadsThePile() {
        TestBench p = new TestBench().open();
        pile(p, CORNER, 7);
        p.clearGrid();
        assertEquals(7, inInventory(p, Items.water_bucket));
        p.tick();
        p.assertInSync();
    }

    @Test
    void theClearButtonDropsWhatDoesNotFit() {
        TestBench p = new TestBench().open();
        pile(p, CORNER, 7);
        fillInventory(p);
        p.server.inventory.setInventorySlotContents(20, null);
        p.clearGrid();
        assertEquals(1, inInventory(p, Items.water_bucket));
        assertEquals(6, p.server.thrownAway.size());
        assertEquals(7, amount(p, Items.water_bucket));
    }

    @Test
    void shiftClickOnTheResultUsesUpAllRounds() {
        TestBench p = withRecipe(new TestBench().open(), 5);
        assertEquals("4 minecraft:brick@0", grid(p, 0));
        p.clickAndTick(0, LEFT, SHIFT_CLICK);
        assertEquals(20, inInventory(p, Items.brick));
        assertEquals(20, inInventory(p, Items.bucket));
        for (int slot = 0; slot < INVENTORY; slot++) assertNull(
            p.onServer.getSlot(slot)
                .getStack());
    }

    @Test
    void aClickOnTheResultUsesUpOneRound() {
        TestBench p = withRecipe(new TestBench().open(), 3);
        p.clickAndTick(0, LEFT, CLICK);
        assertEquals("4 minecraft:brick@0", held(p));
        for (int corner : CORNERS) assertEquals("2 minecraft:water_bucket@0", grid(p, corner));
        assertEquals("4 minecraft:brick@0", grid(p, 0));
        assertEquals(4, inInventory(p, Items.bucket));
    }

    @Test
    void withAFullInventoryEmptyBucketsGoIntoTheChest() {
        TestBench p = new TestBench();
        TileEntityChest chest = p.chest(1, 0, 0, new ItemStack(Items.bucket));
        withRecipe(p.open(), 3);
        fillInventory(p);
        p.clickAndTick(0, LEFT, CLICK);
        assertEquals("5 minecraft:bucket@0", Stacks.text(chest.getStackInSlot(0)));
        assertTrue(p.server.thrownAway.isEmpty());
        for (int corner : CORNERS) assertEquals("2 minecraft:water_bucket@0", grid(p, corner));
    }

    @Test
    void withoutAnyRoomEmptyBucketsDrop() {
        TestBench p = withRecipe(new TestBench().open(), 3);
        fillInventory(p);
        p.clickAndTick(0, LEFT, CLICK);
        assertEquals(4, p.server.thrownAway.size());
        assertEquals("4 minecraft:brick@0", grid(p, 0));
    }

    @Test
    void closingLeavesOnePerSlot() {
        TestBench p = withRecipe(new TestBench().open(), 5);
        Map<String, Integer> before = p.takeInventory();
        p.close();
        for (int corner : CORNERS) assertEquals("1 minecraft:water_bucket@0", grid(p, corner));
        for (int side : SIDES) assertEquals("5 minecraft:clay_ball@0", grid(p, side));
        assertEquals(16, inInventory(p, Items.water_bucket));
        assertEquals(before, p.takeInventory());
    }

    @Test
    void closingPutsBucketsBackIntoTheirChest() {
        TestBench p = new TestBench();
        TileEntityChest chest = p.chest(1, 0, 0, bucket(), bucket(), bucket());
        p.open();
        for (int i = 0; i < 3; i++) {
            p.clickAndTick(TestBench.LIST + i, LEFT, CLICK);
            p.clickAndTick(CORNER, LEFT, CLICK);
        }
        assertEquals("3 minecraft:water_bucket@0", grid(p, CORNER));
        p.close();
        assertEquals("1 minecraft:water_bucket@0", grid(p, CORNER));
        assertEquals("1 minecraft:water_bucket@0", Stacks.text(chest.getStackInSlot(0)));
        assertEquals("1 minecraft:water_bucket@0", Stacks.text(chest.getStackInSlot(1)));
        assertEquals(0, inInventory(p, Items.water_bucket));
    }

    /** Mantle empties the stacks of a broken station in place, and the window only closes afterwards. */
    @Test
    void closingABrokenStationHandsOutNothing() {
        TestBench p = new TestBench().open();
        pile(p, CORNER, 5);
        p.onServer.getSlot(CORNER)
            .getStack().stackSize = 0;
        p.close();
        assertEquals(0, inInventory(p, Items.water_bucket));
        assertTrue(p.server.thrownAway.isEmpty());
    }

    @Test
    void theButtonPutsAllBucketsIntoTheChest() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0);
        p.open();
        pile(p, CORNER, 6);
        p.putBack();
        assertEquals("nothing", grid(p, CORNER));
        assertEquals(6, amount(p, Items.water_bucket));
        assertEquals(0, inInventory(p, Items.water_bucket));
    }

    @Test
    void bucketsLimitTheRounds() {
        assertEquals(5, LiquidContainers.possibleRounds(20, 4, 4));
        assertEquals(5, LiquidContainers.possibleRounds(23, 4, 4));
        // At most 16 in each slot, no matter how many there are
        assertEquals(16, LiquidContainers.possibleRounds(1000, 4, 4));
        assertEquals(8, LiquidContainers.possibleRounds(1000, 1, 2));
        assertEquals(0, LiquidContainers.possibleRounds(3, 4, 4));
    }
}
