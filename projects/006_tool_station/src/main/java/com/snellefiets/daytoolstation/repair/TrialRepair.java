package com.snellefiets.daytoolstation.repair;

import net.minecraft.item.ItemStack;

import tconstruct.library.modifier.ItemModifier;

/** Tries out ingots on a copy, the real tool stays untouched. */
final class TrialRepair implements Calculation.Workpiece {

    private final ItemModifier rule;
    private final Supply supply;
    private final ItemStack[] slots;
    private final ItemStack current;

    TrialRepair(ItemModifier rule, Supply supply, ItemStack[] slots, ItemStack tool) {
        this.rule = rule;
        this.supply = supply;
        this.slots = slots;
        this.current = tool.copy();
    }

    @Override
    public int missing() {
        return supply.missing(current);
    }

    @Override
    public boolean accepts(int slot) {
        return rule.matches(only(slot), current);
    }

    @Override
    public int gain(int slot) {
        ItemStack trial = supply.nearlyEmpty(current);
        int before = supply.missing(trial);
        rule.modify(only(slot), trial);
        return before - supply.missing(trial);
    }

    @Override
    public void consume(int slot) {
        rule.modify(only(slot), current);
    }

    private ItemStack[] only(int slot) {
        return new ItemStack[] { slots[slot] };
    }
}
