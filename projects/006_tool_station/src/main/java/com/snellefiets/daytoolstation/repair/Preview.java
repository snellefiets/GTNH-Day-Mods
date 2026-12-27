package com.snellefiets.daytoolstation.repair;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** What would come out with a button. */
public final class Preview {

    /** 0 = less is missing than one ingot restores. */
    public final int ingots;
    public final Supply supply;
    /** Percent or pieces, see {@link Supply#level}. */
    public final int levelAfter;

    Preview(int ingots, Supply supply, int levelAfter) {
        this.ingots = ingots;
        this.supply = supply;
        this.levelAfter = levelAfter;
    }

    /** null = there is nothing to repair here. */
    @Nullable
    public static Preview of(RepairMode mode, ItemStack[] slots, ItemStack tool) {
        for (MultiRepair rule : RepairRules.wrapped()) {
            Preview preview = rule.preview(mode, slots, tool);
            if (preview != null) return preview;
        }
        return null;
    }
}
