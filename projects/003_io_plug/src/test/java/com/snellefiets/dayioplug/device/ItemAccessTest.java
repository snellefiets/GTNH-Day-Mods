package com.snellefiets.dayioplug.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.BitSet;

import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayioplug.GameStandIn;

class ItemAccessTest {

    private static final int TOP = 1;
    private static final int BOTTOM = 0;

    private final Machine machine = new Machine();
    private long tick;
    private final ItemAccess access = new ItemAccess(machine, () -> tick, new CrashGuard(() -> "test machine"));
    private ItemStack iron;

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    /** Slot 0 is open at the top, slot 1 at the bottom, slot 2 nowhere. */
    private static class Machine extends InventoryBasic implements ISidedInventory {

        private int accessibleQuestions;
        private int insertQuestions;
        private boolean isEndless;
        private int crashingSlot = -1;

        Machine() {
            super("machine", false, 3);
        }

        @Override
        public int[] getAccessibleSlotsFromSide(int side) {
            accessibleQuestions++;
            if (side == TOP) return new int[] { 0, 99 };
            return side == BOTTOM ? new int[] { 1 } : null;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot == crashingSlot) throw new IllegalStateException();
            return super.getStackInSlot(slot);
        }

        @Override
        public boolean canInsertItem(int slot, ItemStack stack, int side) {
            insertQuestions++;
            return isEndless ? canInsertItem(slot, stack, side) : side == TOP;
        }

        @Override
        public boolean canExtractItem(int slot, ItemStack stack, int side) {
            return side == BOTTOM;
        }
    }

    /** It does not matter where the plug sits, and slots that do not exist are left out. */
    @Test
    void slotsOfAllSidesCount() {
        assertEquals(slots(0, 1), access.reachable());
    }

    @Test
    void everySideHasItsOwnRules() {
        iron = new ItemStack(Items.iron_ingot);
        assertTrue(access.canInsert(0, iron));
        assertFalse(access.canInsert(1, iron));
        assertFalse(access.canExtract(0, iron));
        assertTrue(access.canExtract(1, iron));
        assertFalse(access.canInsert(2, iron));
    }

    @Test
    void sidesAreReadOncePerTick() {
        iron = new ItemStack(Items.iron_ingot);
        for (int i = 0; i < 10; i++) access.canInsert(0, iron);
        assertEquals(6, machine.accessibleQuestions);
        tick++;
        access.canInsert(0, iron);
        assertEquals(12, machine.accessibleQuestions);
    }

    @Test
    void slotThatCrashesIsLeftOut() {
        machine.crashingSlot = 1;
        assertEquals(slots(0), access.reachable());
        assertNull(access.contents(1));
        assertNull(access.contents(99));
    }

    /** An endless question costs a lot of time, and the check asks thousands of them. */
    @Test
    void endlessSlotIsOnlyAskedOnce() {
        iron = new ItemStack(Items.iron_ingot);
        machine.isEndless = true;
        assertFalse(access.canInsert(0, iron));
        int questions = machine.insertQuestions;
        assertFalse(access.canInsert(0, iron));
        assertEquals(questions, machine.insertQuestions);
    }

    @Test
    void withoutRulesPerSideEverySlotIsOpen() {
        iron = new ItemStack(Items.iron_ingot);
        ItemAccess chest = new ItemAccess(
            new InventoryBasic("chest", false, 3),
            () -> tick,
            new CrashGuard(() -> "test chest"));
        assertEquals(slots(0, 1, 2), chest.reachable());
        assertTrue(chest.canInsert(2, iron));
        assertTrue(chest.canExtract(2, iron));
    }

    private static BitSet slots(int... slots) {
        BitSet set = new BitSet();
        for (int slot : slots) set.set(slot);
        return set;
    }
}
