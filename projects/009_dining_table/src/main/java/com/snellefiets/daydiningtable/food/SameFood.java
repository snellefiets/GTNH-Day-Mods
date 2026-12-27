package com.snellefiets.daydiningtable.food;

import java.util.List;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** Compares food by kind, no matter how much there is of it. */
public final class SameFood {

    private SameFood() {}

    static boolean isSame(@Nullable ItemStack a, @Nullable ItemStack b) {
        return a != null && b != null && a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    public static boolean isAnyOf(@Nullable ItemStack food, List<ItemStack> kinds) {
        for (ItemStack kind : kinds) {
            if (isSame(food, kind)) return true;
        }
        return false;
    }
}
