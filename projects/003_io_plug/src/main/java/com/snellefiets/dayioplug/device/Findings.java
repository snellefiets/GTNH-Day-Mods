package com.snellefiets.dayioplug.device;

import java.util.BitSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

/**
 * What is known about a model, see {@link NeighborDevice#model}. A yes is final and applies to all devices of this
 * model. A no applies until someone opens a window the next time: some slots only accept something once a recipe is set
 * in the device.
 */
final class Findings {

    private enum Answer {
        YES,
        NO,
        /** Cannot be told right now, for example because the tank is full. */
        UNKNOWN
    }

    /** Two, because some slots only give out empty buckets, like the fuel in the furnace towards the bottom. */
    private static final Item[] FOREIGN_ITEMS = { Items.iron_ingot, Items.bucket };

    /** These four first, then all others. */
    private static final String[] COMMON_FLUIDS = { "water", "steam", "lava", "creosote" };

    /** Only set if the device names its slots itself. Then there is nothing to ask. */
    private final SlotMap fixed;

    private final BitSet reachable = new BitSet();
    private final BitSet insertable = new BitSet();
    private final BitSet extractable = new BitSet();
    /** See {@link SlotMap#classify}. */
    private boolean dependsOnContents;
    private SlotMap slots;
    /** See {@link SlotMap#isStorage}. null = not asked yet. */
    private Boolean isStorage;

    /** What the thorough check still wants to ask, null = it is finished. */
    private Iterator<ItemStack> samples;
    private int askedCount;
    private final BitSet pending = new BitSet();
    /** Which item in the row was the first that a slot accepted that says no to all common ones? Negative = its ID. */
    private final Map<Integer, Integer> firstAccepted = new HashMap<>();

    /** null = not asked yet. */
    private Answer fluidIn;
    private Answer fluidOut;

    /** @param thorough may the thorough check run as well? */
    Findings(NeighborDevice device, boolean thorough) {
        fixed = device.fixedSlots();
        if (fixed != null) return;
        askNow(device);
        if (!thorough) return;
        pending.or(reachable);
        if (!extractable.isEmpty()) pending.andNot(insertable);
        if (!pending.isEmpty() && !device.neverAccepts()) samples = SampleItems.all();
    }

    void askAgain(NeighborDevice device, ItemStack[] carried) {
        if (fluidIn != Answer.YES) fluidIn = null;
        if (fluidOut != Answer.YES) fluidOut = null;
        if (fixed != null) return;
        if (Boolean.FALSE.equals(isStorage)) isStorage = null;
        askNow(device);
        for (ItemStack stack : carried) askWith(device, stack);
    }

    // region Slots

    SlotMap slots() {
        if (fixed != null) return fixed;
        if (slots == null) slots = SlotMap.classify(reachable, insertable, extractable, dependsOnContents);
        return slots;
    }

    /** Is the thorough check still running? */
    boolean isUnfinished() {
        return samples != null;
    }

    /** Asks with the common items and with everything that is in the device right now. */
    private void askNow(NeighborDevice device) {
        reachable.or(device.reachable());
        for (int slot = reachable.nextSetBit(0); slot >= 0; slot = reachable.nextSetBit(slot + 1)) {
            ItemStack contents = device.contents(slot);
            if (!extractable.get(slot)) askExtract(device, slot, contents);
            if (!insertable.get(slot) && acceptsCommon(device, slot, contents)) recordYes(insertable, slot);
        }
        // A barrel only accepts more of its contents, and those are in another slot
        for (int slot = reachable.nextSetBit(0); slot >= 0; slot = reachable.nextSetBit(slot + 1)) {
            askWith(device, device.contents(slot));
        }
    }

    /** Some things only fit with saved data, such as a gene sequence, and those are in no list. */
    private void askWith(NeighborDevice device, ItemStack stack) {
        if (stack == null) return;
        ItemStack single = stack.copy();
        single.stackSize = 1;
        for (int slot = reachable.nextSetBit(0); slot >= 0; slot = reachable.nextSetBit(slot + 1)) {
            if (insertable.get(slot) || !device.canInsert(slot, single)) continue;
            firstAccepted.put(slot, -Item.getIdFromItem(single.getItem()));
            recordYes(insertable, slot);
        }
    }

    private void recordYes(BitSet answers, int slot) {
        answers.set(slot);
        slots = null;
        isStorage = null;
    }

    /** If the slot only gives out what is in it but nothing foreign, the device goes by its contents. */
    private void askExtract(NeighborDevice device, int slot, ItemStack contents) {
        boolean foreign = false;
        for (Item item : FOREIGN_ITEMS) {
            if (contents == null || contents.getItem() != item) foreign |= device.canExtract(slot, new ItemStack(item));
        }
        boolean own = contents != null && device.canExtract(slot, contents);
        if (own && !foreign) dependsOnContents = true;
        if (foreign || own) recordYes(extractable, slot);
    }

    private static boolean acceptsCommon(NeighborDevice device, int slot, ItemStack contents) {
        if (contents != null) {
            ItemStack single = contents.copy();
            single.stackSize = 1;
            if (device.canInsert(slot, single)) return true;
        }
        for (ItemStack sample : SampleItems.common()) {
            if (device.canInsert(slot, sample)) return true;
        }
        return false;
    }

    /**
     * Asks the pending slots with all items of the pack, as far as the time allows.
     *
     * @param deadline the end, by {@link System#nanoTime}
     */
    void askThoroughly(NeighborDevice device, long deadline) {
        while (samples != null && System.nanoTime() < deadline) {
            if (pending.isEmpty() || !samples.hasNext()) {
                pending.clear();
                samples = null;
                return;
            }
            ItemStack sample = samples.next();
            askedCount++;
            for (int slot = pending.nextSetBit(0); slot >= 0; slot = pending.nextSetBit(slot + 1)) {
                ask(device, slot, sample);
            }
        }
    }

    private void ask(NeighborDevice device, int slot, ItemStack sample) {
        if (!insertable.get(slot) && device.canInsert(slot, sample)) {
            firstAccepted.put(slot, askedCount);
            recordYes(insertable, slot);
        }
        // What is in a full slot says nothing about the others, see dependsOnContents
        if (!extractable.get(slot) && device.contents(slot) == null && device.canExtract(slot, sample))
            recordYes(extractable, slot);
        // Whether something would also come out of an input only counts if there is no other output
        if (insertable.get(slot) && !extractable.isEmpty()) pending.clear(slot);
    }

    boolean isStorage(NeighborDevice device) {
        if (isStorage == null) isStorage = slots().isStorage(slot -> acceptedItems(device, slot));
        return isStorage;
    }

    /** Two slots with the same answer accept the same things. null = cannot be told right now. */
    private Object acceptedItems(NeighborDevice device, int slot) {
        ItemStack contents = device.contents(slot);
        boolean onlyOwn = contents != null;
        List<ItemStack> common = SampleItems.common();
        BitSet accepted = new BitSet();
        for (int i = 0; i < common.size(); i++) {
            if (!device.canInsert(slot, common.get(i))) continue;
            accepted.set(i);
            onlyOwn = onlyOwn && common.get(i)
                .isItemEqual(contents);
        }
        // In an Input Bus from GregTech a full slot only accepts more of the same
        if (onlyOwn) return null;
        return accepted.isEmpty() ? firstAccepted.get(slot) : accepted;
    }

    // endregion
    // region Fluid

    boolean acceptsFluid(NeighborDevice device) {
        if (fluidIn == null && device.answersYet()) fluidIn = askInsert(device);
        return fluidIn != null && fluidIn != Answer.NO;
    }

    boolean givesFluid(NeighborDevice device) {
        if (fluidOut == null && device.answersYet()) fluidOut = askExtract(device);
        return fluidOut != null && fluidOut != Answer.NO;
    }

    private static Answer askInsert(NeighborDevice device) {
        boolean full = false;
        for (FluidTankInfo tank : device.allTanks()) {
            if (tank.fluid == null) continue;
            if (device.canInsertFluid(tank.fluid.getFluid())) return Answer.YES;
            full |= tank.fluid.amount >= tank.capacity;
        }
        for (String name : COMMON_FLUIDS) {
            Fluid fluid = FluidRegistry.getFluid(name);
            if (fluid != null && device.canInsertFluid(fluid)) return Answer.YES;
        }
        for (Fluid fluid : FluidRegistry.getRegisteredFluids()
            .values()) {
            if (device.canInsertFluid(fluid)) return Answer.YES;
        }
        return full ? Answer.UNKNOWN : Answer.NO;
    }

    private static Answer askExtract(NeighborDevice device) {
        boolean empty = true;
        for (FluidTankInfo tank : device.possibleOutputTanks()) {
            FluidStack contents = tank.fluid;
            if (contents == null || contents.amount <= 0) continue;
            if (device.canExtractFluid(contents)) return Answer.YES;
            empty = false;
        }
        return empty ? Answer.UNKNOWN : Answer.NO;
    }

    // endregion
}
