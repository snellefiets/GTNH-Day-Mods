package com.snellefiets.daylib.api.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** One slot of a {@link BodyInventory} in a window. */
public final class BodySlot extends Slot {

    private final BodyInventory body;
    private final BodyCell cell;

    BodySlot(BodyInventory body, int index, BodyCell cell, SlotGrid grid) {
        super(body, index, grid.x(cell.index), grid.y(cell.index));
        this.body = body;
        this.cell = cell;
    }

    public BodyPart part() {
        return cell.part;
    }

    /** The number of this slot within its part. */
    public int partIndex() {
        return cell.index;
    }

    /** The slots inside the knapsack show only while one is worn or one of them holds something. */
    public boolean isVisible() {
        return cell.part != BodyPart.KNAPSACK || cell.index == 0 || body.holdsKnapsackThings();
    }

    /** Whether it lights up under the mouse. */
    @Override
    public boolean func_111238_b() {
        return isVisible();
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return body.isItemValidForSlot(getSlotIndex(), stack);
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        return body.canTakeOff(getSlotIndex());
    }

    @Override
    public int getSlotStackLimit() {
        return body.stackLimit(getSlotIndex());
    }
}
