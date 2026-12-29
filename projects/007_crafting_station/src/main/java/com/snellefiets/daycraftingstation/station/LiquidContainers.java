package com.snellefiets.daycraftingstation.station;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;

import org.jetbrains.annotations.Nullable;

/** Full buckets and the like. They pile up in the crafting grid, everywhere else each one needs a slot of its own. */
public final class LiquidContainers {

    /** As many as empty buckets. */
    public static final int MOST_PER_SLOT = 16;

    private LiquidContainers() {}

    /** Asking the item for its empty container would be simpler, but the tools of GregTech wear down from that. */
    public static boolean mayPileUp(@Nullable ItemStack stack) {
        return stack != null && stack.getMaxStackSize() == 1 && FluidContainerRegistry.isFilledContainer(stack);
    }

    /** More than one on top of each other. This must only exist in the crafting grid. */
    public static boolean isPile(@Nullable ItemStack stack) {
        return stack != null && stack.stackSize > 1 && mayPileUp(stack);
    }

    /** Leaves one in the pile and returns the rest. */
    static ItemStack takeAllButOne(ItemStack pile) {
        return pile.splitStack(pile.stackSize - 1);
    }

    /**
     * For so many rounds of a recipe the buckets are enough.
     *
     * @param available all the player has within reach
     * @param slots     where they go in the grid
     * @param perRound  how many a single round needs
     */
    public static int possibleRounds(int available, int slots, int perRound) {
        return Math.min(available, slots * MOST_PER_SLOT) / perRound;
    }
}
