package com.snellefiets.dayioplug.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.BitSet;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayioplug.GameStandIn;

class FindingsTest {

    private static final boolean QUICK = false;
    private static final int CAPACITY = 1000;

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    /** Slot 0 accepts one kind of item, slot 1 only gives. One tank. */
    private static class Machine implements Questions {

        private SlotMap fixed;
        private Item accepted = Items.iron_ingot;
        private final ItemStack[] contents = new ItemStack[2];
        private boolean hasStarted = true;
        private FluidStack inTank;
        private Fluid acceptedFluid;
        private boolean isDrainable;

        @Override
        public SlotMap fixedSlots() {
            return fixed;
        }

        @Override
        public boolean neverAccepts() {
            return false;
        }

        @Override
        public BitSet reachable() {
            BitSet slots = new BitSet();
            slots.set(0, contents.length);
            return slots;
        }

        @Override
        public ItemStack contents(int slot) {
            return contents[slot];
        }

        @Override
        public boolean canInsert(int slot, ItemStack stack) {
            return slot == 0 && stack.getItem() == accepted;
        }

        @Override
        public boolean canExtract(int slot, ItemStack stack) {
            return slot == 1;
        }

        @Override
        public boolean answersYet() {
            return hasStarted;
        }

        @Override
        public FluidTankInfo[] allTanks() {
            return new FluidTankInfo[] { new FluidTankInfo(inTank, CAPACITY) };
        }

        @Override
        public FluidTankInfo[] possibleOutputTanks() {
            return allTanks();
        }

        @Override
        public boolean canInsertFluid(Fluid fluid) {
            boolean isFull = inTank != null && inTank.amount >= CAPACITY;
            return !isFull && fluid == acceptedFluid;
        }

        @Override
        public boolean canExtractFluid(FluidStack contents) {
            return isDrainable;
        }
    }

    private final Machine machine = new Machine();

    // region Slots

    @Test
    void whatAcceptsIsInputAndWhatGivesIsOutput() {
        SlotMap slots = new Findings(machine, QUICK).slots();
        assertEquals(1, slots.count(Mode.INPUT));
        assertEquals(0, slots.slot(Mode.INPUT, 1));
        assertEquals(1, slots.count(Mode.OUTPUT));
        assertEquals(1, slots.slot(Mode.OUTPUT, 1));
    }

    @Test
    void deviceThatNamesItsSlotsIsNotAsked() {
        machine.fixed = SlotMap.fixed(0, 2, 0, 0);
        assertSame(machine.fixed, new Findings(machine, QUICK).slots());
    }

    /** A slot that only takes one rare thing is found as soon as the player carries it along. */
    @Test
    void carriedItemFindsTheInput() {
        machine.accepted = Items.nether_star;
        Findings findings = new Findings(machine, QUICK);
        assertEquals(
            0,
            findings.slots()
                .count(Mode.INPUT));
        findings.askAgain(machine, new ItemStack[] { null, new ItemStack(Items.nether_star) });
        assertEquals(
            1,
            findings.slots()
                .count(Mode.INPUT));
    }

    // endregion
    // region Fluid

    @Test
    void tankThatRefusesEverythingIsNoInput() {
        assertFalse(new Findings(machine, QUICK).acceptsFluid(machine));
        machine.acceptedFluid = FluidRegistry.LAVA;
        assertTrue(new Findings(machine, QUICK).acceptsFluid(machine));
    }

    /** A full tank refuses as well, that says nothing about later. */
    @Test
    void fullTankMayBeAnInput() {
        machine.inTank = new FluidStack(FluidRegistry.WATER, CAPACITY);
        assertTrue(new Findings(machine, QUICK).acceptsFluid(machine));
    }

    @Test
    void emptyTankMayBeAnOutput() {
        assertTrue(new Findings(machine, QUICK).givesFluid(machine));
        machine.inTank = new FluidStack(FluidRegistry.WATER, 1);
        assertFalse(new Findings(machine, QUICK).givesFluid(machine));
        machine.isDrainable = true;
        assertTrue(new Findings(machine, QUICK).givesFluid(machine));
    }

    @Test
    void noAppliesUntilTheNextWindow() {
        Findings findings = new Findings(machine, QUICK);
        assertFalse(findings.acceptsFluid(machine));
        machine.acceptedFluid = FluidRegistry.WATER;
        assertFalse(findings.acceptsFluid(machine));
        findings.askAgain(machine, new ItemStack[0]);
        assertTrue(findings.acceptsFluid(machine));
        machine.acceptedFluid = null;
        findings.askAgain(machine, new ItemStack[0]);
        assertTrue(findings.acceptsFluid(machine), "A yes is final");
    }

    /** While a machine is starting up its no does not count. */
    @Test
    void answerIsOnlyRememberedAfterStarting() {
        machine.acceptedFluid = FluidRegistry.WATER;
        machine.hasStarted = false;
        Findings findings = new Findings(machine, QUICK);
        assertFalse(findings.acceptsFluid(machine));
        machine.hasStarted = true;
        assertTrue(findings.acceptsFluid(machine));
    }

    // endregion
}
