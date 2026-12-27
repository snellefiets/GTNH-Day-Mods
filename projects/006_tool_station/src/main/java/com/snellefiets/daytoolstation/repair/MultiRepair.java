package com.snellefiets.daytoolstation.repair;

import java.util.Arrays;
import java.util.Objects;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import tconstruct.library.crafting.ModifyBuilder;
import tconstruct.library.modifier.IModifyable;
import tconstruct.library.modifier.ItemModifier;

/**
 * Repair rule of Tinkers that takes several ingots at once. It runs the old rule ingot by ingot, as the player would by
 * hand, and then
 * tells the station how many to take from which slot. So it never calculates anything itself.
 */
public final class MultiRepair extends ItemModifier {

    /** From here the station reads how much it takes per filled slot. */
    private static final String CONSUMPTION = "ToRemove";

    private final ItemModifier rule;
    private final Supply supply;
    /**
     * What {@link #matches} decided, until {@link #modify} carries it out. Client and server calculate in parallel.
     */
    private final ThreadLocal<RepairJob> decided = new ThreadLocal<>();

    MultiRepair(ItemModifier rule, Supply supply) {
        super(new ItemStack[0], rule.effectIndex, rule.key);
        this.rule = rule;
        this.supply = supply;
    }

    // region Rule

    @Override
    public boolean matches(ItemStack[] slots, ItemStack tool) {
        decided.remove();
        RepairJob job = plan(Choices.choiceFor(tool), slots, tool);
        if (job == null || job.count() == 0) return false;
        decided.set(job);
        return true;
    }

    @Override
    public void modify(ItemStack[] slots, ItemStack tool) {
        RepairJob job = decided.get();
        decided.remove();
        // Whoever did not ask first gets the old rule
        if (job == null || job.slots != slots) {
            rule.modify(slots, tool);
        } else {
            perform(job, tool);
        }
    }

    @Override
    public void addMatchingEffect(ItemStack tool) {
        rule.addMatchingEffect(tool);
    }

    @Override
    public boolean validType(IModifyable tool) {
        return rule.validType(tool);
    }

    // endregion

    /** null = the rule does not match. Zero ingots means: it matches, but none is worth it. */
    @Nullable
    private RepairJob plan(RepairMode mode, ItemStack[] slots, ItemStack tool) {
        if (mode == RepairMode.SINGLE || !fitsSeparately(slots, tool) || otherRuleFits(slots, tool)) {
            return rule.matches(slots, tool) ? RepairJob.asBefore(slots) : null;
        }
        // For a javelin both rules have to come to the same number
        MultiRepair counting = RepairRules.wrapped()
            .stream()
            .filter(wrapper -> wrapper.fitsSeparately(slots, tool))
            .findFirst()
            .orElse(this);
        int[] available = Arrays.stream(slots)
            .mapToInt(material -> material == null ? 0 : material.stackSize)
            .toArray();
        Calculation.LastIngot lastIngot = mode == RepairMode.FULL ? Calculation.LastIngot.IS_USED_IN_PART
            : Calculation.LastIngot.STAYS_IN_THE_SLOT;
        TrialRepair trial = new TrialRepair(counting.rule, counting.supply, slots, tool);
        return RepairJob.counted(slots, Calculation.count(trial, available, lastIngot));
    }

    /** Does every filled slot also match on its own? */
    private boolean fitsSeparately(ItemStack[] slots, ItemStack tool) {
        return validType((IModifyable) tool.getItem()) && Arrays.stream(slots)
            .anyMatch(Objects::nonNull)
            && Arrays.stream(slots)
                .allMatch(material -> material == null || rule.matches(new ItemStack[] { material }, tool));
    }

    /**
     * A diamond can repair a diamond tool and improve it at the same time. Then both rules would run, and one would
     * overwrite the consumption of the other. So there it stays at one per slot.
     */
    private static boolean otherRuleFits(ItemStack[] slots, ItemStack tool) {
        IModifyable item = (IModifyable) tool.getItem();
        for (ItemModifier other : ModifyBuilder.instance.itemModifiers) {
            if (!(other instanceof MultiRepair) && other.matches(slots, tool) && other.validType(item)) return true;
        }
        return false;
    }

    private void perform(RepairJob job, ItemStack tool) {
        if (job.isAsBefore()) {
            rule.modify(job.slots, tool);
            return;
        }
        for (int slot = 0; slot < job.slots.length; slot++) {
            ItemStack[] single = { job.slots[slot] };
            for (int i = 0; i < job.amounts[slot]; i++) {
                // A javelin can still be missing ammo when it has long been intact
                if (rule.matches(single, tool)) rule.modify(single, tool);
            }
        }
        Supply.toolTag(tool)
            .setIntArray(CONSUMPTION, job.perFilledSlot());
    }

    /** null = this rule has nothing to do with the tool or the material. */
    @Nullable
    Preview preview(RepairMode mode, ItemStack[] slots, ItemStack tool) {
        if (!validType((IModifyable) tool.getItem())) return null;
        RepairJob job = plan(mode, slots, tool);
        if (job == null) return null;
        ItemStack after = tool.copy();
        if (job.count() > 0) perform(job, after);
        return new Preview(job.count(), supply, supply.level(after));
    }

    Supply supply() {
        return supply;
    }
}
