package com.snellefiets.dayhopperplus.hopper;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayhopperplus.GameStandIn;

class TransferTest {

    private static final int BOTTOM = 0;
    private static final int SIDE = 4;
    private static final int[] NO_ANSWER = null;

    private final Storage own = new Storage(1);

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    // region Putting in

    @Test
    void pushMovesOneItem() {
        Storage target = new Storage(1);
        own.put(0, Items.coal, 3);
        assertTrue(Transfer.push(own, 1, target, SIDE));
        assertCounts(2, own, 1, target);
    }

    @Test
    void pushAlsoEmptiesSlotsThatAreNoLongerOffered() {
        Storage target = new Storage(1);
        Storage shrunk = new Storage(3);
        shrunk.offered = 1;
        shrunk.put(2, Items.coal, 1);
        assertTrue(Transfer.push(shrunk, 3, target, SIDE));
        assertCounts(0, shrunk, 1, target);
    }

    @Test
    void pushTriesTheNextSlotIfOneItemDoesNotFit() {
        Storage target = new Storage(1);
        target.put(0, Items.coal, 5);
        Storage mixed = new Storage(2);
        mixed.put(0, Items.stick, 1);
        mixed.put(1, Items.coal, 1);
        assertTrue(Transfer.push(mixed, 2, target, SIDE));
        assertEquals(
            Items.stick,
            mixed.getStackInSlot(0)
                .getItem());
        assertCounts(1, mixed, 6, target);
    }

    @Test
    void refusedItemStaysHere() {
        Storage target = new Storage(1);
        target.put(0, Items.stick, 5);
        own.put(0, Items.coal, 3);
        assertFalse(Transfer.push(own, 1, target, SIDE));
        assertCounts(3, own, 5, target);
    }

    @Test
    void fullTargetIsNotEvenTried() {
        Storage target = new Storage(1);
        target.put(0, Items.coal, 64);
        own.put(0, Items.coal, 3);
        assertFalse(Transfer.push(own, 1, target, SIDE));
        assertEquals(0, own.taken);
    }

    @Test
    void pushOnlyUsesTheSlotsOfTheTouchedSide() {
        SidedStorage target = new SidedStorage(2);
        target.slotsAtSide = new int[] { 1 };
        own.put(0, Items.coal, 1);
        assertTrue(Transfer.push(own, 1, target, SIDE));
        assertEquals(1, target.getStackInSlot(1).stackSize);
    }

    @Test
    void targetWithoutAnAnswerCountsAsFull() {
        SidedStorage target = new SidedStorage(1);
        target.slotsAtSide = NO_ANSWER;
        own.put(0, Items.coal, 3);
        assertFalse(assertDoesNotThrow(() -> Transfer.push(own, 1, target, SIDE)));
        assertCounts(3, own, 0, target);
    }

    // endregion
    // region Taking out

    @Test
    void pullMovesOneItem() {
        Storage source = new Storage(2);
        source.put(1, Items.coal, 3);
        assertTrue(Transfer.pull(own, source, SIDE));
        assertCounts(1, own, 2, source);
    }

    @Test
    void nothingIsTakenOutWithoutRoomHere() {
        Storage source = new Storage(1);
        source.put(0, Items.coal, 3);
        own.put(0, Items.stick, 1);
        assertFalse(Transfer.pull(own, source, SIDE));
        assertEquals(0, source.taken);
    }

    @Test
    void differentTagsDoNotStack() {
        Storage source = new Storage(1);
        source.put(0, Items.coal, 1);
        source.getStackInSlot(0)
            .setTagCompound(new NBTTagCompound());
        source.getStackInSlot(0)
            .getTagCompound()
            .setInteger("mark", 1);
        own.put(0, Items.coal, 1);
        assertFalse(Transfer.pull(own, source, SIDE));
        assertCounts(1, own, 1, source);
    }

    @Test
    void whatComesOutAtTheBottomIsTakenAtEverySide() {
        SidedStorage furnace = new SidedStorage(2);
        furnace.slotsAtSide = new int[] { 0 };
        furnace.slotsAtBottom = new int[] { 1 };
        furnace.put(0, Items.stick, 1);
        assertFalse(Transfer.pull(own, furnace, SIDE), "nothing finished yet");
        furnace.put(1, Items.coal, 1);
        assertTrue(Transfer.pull(own, furnace, SIDE));
        assertEquals(
            Items.coal,
            own.getStackInSlot(0)
                .getItem());
    }

    @Test
    void withoutSlotsAtTheBottomTheTouchedSideCounts() {
        for (int[] bottom : new int[][] { {}, NO_ANSWER }) {
            SidedStorage source = new SidedStorage(1);
            source.slotsAtSide = new int[] { 0 };
            source.slotsAtBottom = bottom;
            source.put(0, Items.coal, 1);
            assertTrue(Transfer.pull(new Storage(1), source, SIDE));
        }
    }

    @Test
    void sourceWithoutAnyAnswerGivesNothing() {
        SidedStorage source = new SidedStorage(1);
        source.slotsAtSide = NO_ANSWER;
        source.slotsAtBottom = NO_ANSWER;
        source.put(0, Items.coal, 1);
        assertFalse(Transfer.pull(own, source, SIDE));
    }

    @Test
    void lockedSlotGivesNothing() {
        SidedStorage source = new SidedStorage(1);
        source.isLocked = true;
        source.put(0, Items.coal, 1);
        assertFalse(Transfer.pull(own, source, SIDE));
        assertCounts(0, own, 1, source);
    }

    // endregion
    // region Storages that crash

    @Test
    void itemComesBackIfTheTargetCrashesBeforeTakingIt() {
        Storage target = new Storage(1);
        target.crash = Crash.BEFORE_STORING;
        own.put(0, Items.coal, 3);
        assertThrows(IllegalStateException.class, () -> Transfer.push(own, 1, target, SIDE));
        assertCounts(3, own, 0, target);
    }

    @Test
    void itemIsNotDoubledIfTheTargetCrashesAfterTakingIt() {
        Storage target = new Storage(1);
        target.crash = Crash.AFTER_STORING;
        own.put(0, Items.coal, 3);
        assertThrows(IllegalStateException.class, () -> Transfer.push(own, 1, target, SIDE));
        assertCounts(2, own, 1, target);
        assertThrows(IllegalStateException.class, () -> Transfer.push(own, 1, target, SIDE));
        assertCounts(1, own, 2, target);
    }

    @Test
    void nothingArrivesIfTheSourceCrashesBeforeGivingIt() {
        Storage source = new Storage(1);
        source.put(0, Items.coal, 3);
        source.crash = Crash.BEFORE_TAKING;
        assertThrows(IllegalStateException.class, () -> Transfer.pull(own, source, SIDE));
        assertCounts(0, own, 3, source);
    }

    @Test
    void itemIsNotLostIfTheSourceCrashesAfterGivingIt() {
        for (int amount : new int[] { 3, 1 }) {
            Storage here = new Storage(1);
            Storage source = new Storage(1);
            source.put(0, Items.coal, amount);
            source.crash = Crash.AFTER_TAKING;
            assertThrows(IllegalStateException.class, () -> Transfer.pull(here, source, SIDE));
            assertCounts(1, here, amount - 1, source);
        }
    }

    // endregion

    private static void assertCounts(int expectedHere, IInventory here, int expectedThere, IInventory there) {
        assertEquals(expectedHere + " and " + expectedThere, count(here) + " and " + count(there));
    }

    private static int count(IInventory inventory) {
        int count = 0;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack != null) count += stack.stackSize;
        }
        return count;
    }

    private enum Crash {
        NEVER,
        BEFORE_STORING,
        AFTER_STORING,
        BEFORE_TAKING,
        AFTER_TAKING
    }

    private static class Storage extends InventoryBasic {

        private int offered;
        private int taken;
        private Crash crash = Crash.NEVER;

        Storage(int slots) {
            super("storage", false, slots);
            offered = slots;
        }

        void put(int slot, Item item, int amount) {
            super.setInventorySlotContents(slot, new ItemStack(item, amount));
        }

        private void crashIf(Crash moment) {
            if (crash == moment) throw new IllegalStateException(moment.name());
        }

        @Override
        public int getSizeInventory() {
            return offered;
        }

        @Override
        public boolean isItemValidForSlot(int slot, ItemStack stack) {
            crashIf(Crash.BEFORE_STORING);
            return true;
        }

        @Override
        public void setInventorySlotContents(int slot, ItemStack stack) {
            super.setInventorySlotContents(slot, stack);
            crashIf(Crash.AFTER_STORING);
        }

        @Override
        public void markDirty() {
            crashIf(Crash.AFTER_STORING);
        }

        @Override
        public ItemStack decrStackSize(int slot, int amount) {
            crashIf(Crash.BEFORE_TAKING);
            taken++;
            ItemStack stack = super.decrStackSize(slot, amount);
            crashIf(Crash.AFTER_TAKING);
            return stack;
        }
    }

    /** Every side but the bottom gives the same answer. */
    private static final class SidedStorage extends Storage implements ISidedInventory {

        private int[] slotsAtSide = { 0 };
        private int[] slotsAtBottom = { 0 };
        private boolean isLocked;

        SidedStorage(int slots) {
            super(slots);
        }

        @Override
        public int[] getAccessibleSlotsFromSide(int side) {
            return side == BOTTOM ? slotsAtBottom : slotsAtSide;
        }

        @Override
        public boolean canInsertItem(int slot, ItemStack stack, int side) {
            return true;
        }

        @Override
        public boolean canExtractItem(int slot, ItemStack stack, int side) {
            return !isLocked;
        }
    }
}
