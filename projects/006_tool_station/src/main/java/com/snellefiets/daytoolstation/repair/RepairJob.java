package com.snellefiets.daytoolstation.repair;

import java.util.Arrays;

import net.minecraft.item.ItemStack;

/** How many ingots one repair takes from which slot. */
final class RepairJob {

    private enum Kind {
        /** All slots at once through the old rule, and Tinkers determines the consumption. */
        AS_BEFORE,
        COUNTED
    }

    final ItemStack[] slots;
    final int[] amounts;
    private final Kind kind;

    private RepairJob(ItemStack[] slots, int[] amounts, Kind kind) {
        this.slots = slots;
        this.amounts = amounts;
        this.kind = kind;
    }

    static RepairJob asBefore(ItemStack[] slots) {
        int[] oneEach = Arrays.stream(slots)
            .mapToInt(material -> material == null ? 0 : 1)
            .toArray();
        return new RepairJob(slots, oneEach, Kind.AS_BEFORE);
    }

    static RepairJob counted(ItemStack[] slots, int[] amounts) {
        return new RepairJob(slots, amounts, Kind.COUNTED);
    }

    boolean isAsBefore() {
        return kind == Kind.AS_BEFORE;
    }

    int count() {
        return Arrays.stream(amounts)
            .sum();
    }

    int[] perFilledSlot() {
        return Calculation.perFilledSlot(amounts, slot -> slots[slot] != null);
    }
}
