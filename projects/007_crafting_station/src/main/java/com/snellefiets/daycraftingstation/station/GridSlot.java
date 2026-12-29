package com.snellefiets.daycraftingstation.station;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import tconstruct.api.IExtendedStackLimitProvider;
import tconstruct.tools.inventory.CraftingStationContainer;

/** A slot of the crafting grid. Full buckets pile up in it, but only come out one at a time. */
final class GridSlot extends Slot implements IExtendedStackLimitProvider {

    GridSlot(InventoryCrafting grid, Slot original) {
        super(grid, original.getSlotIndex(), original.xDisplayPosition, original.yDisplayPosition);
    }

    @Override
    public int getExtendedStackLimit(int slot, ItemStack stack) {
        return LiquidContainers.mayPileUp(stack) ? LiquidContainers.MOST_PER_SLOT
            : Math.min(getSlotStackLimit(), stack.getMaxStackSize());
    }

    @Override
    public ItemStack decrStackSize(int amount) {
        return super.decrStackSize(LiquidContainers.isPile(getStack()) ? 1 : amount);
    }

    /** Is there a pile, or would this stack start one? */
    boolean isPileWith(@Nullable ItemStack held) {
        ItemStack stack = getStack();
        return LiquidContainers.isPile(stack)
            || LiquidContainers.mayPileUp(stack) && CraftingStationContainer.stacksCanMerge(stack, held);
    }
}
