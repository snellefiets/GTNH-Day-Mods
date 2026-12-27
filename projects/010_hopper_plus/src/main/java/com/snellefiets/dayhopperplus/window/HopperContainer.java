package com.snellefiets.dayhopperplus.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.snellefiets.dayhopperplus.hopper.TileHopperPlus;

/** The open window: one to five slots in the middle at the top, the inventory below. */
public final class HopperContainer extends Container {

    public static final int SLOT_SIZE = 18;
    private static final int SLOTS_Y = 20;

    /** Left edge of a single slot that sits exactly in the middle. */
    private static final int CENTER_X = 80;
    private static final int MARGIN = 8;
    private static final int COLUMNS = 9;
    private static final int ROWS = 3;
    private static final int INVENTORY_Y = 51;
    private static final int HOTBAR_Y = 109;

    public final TileHopperPlus hopper;
    public final int slots;

    public HopperContainer(InventoryPlayer inventory, TileHopperPlus hopper, int slots) {
        this.hopper = hopper;
        this.slots = slots;
        for (int i = 0; i < slots; i++) {
            addSlotToContainer(new Slot(hopper, i, left() + i * SLOT_SIZE, SLOTS_Y));
        }
        for (int i = 0; i < ROWS * COLUMNS; i++) {
            addSlotToContainer(
                new Slot(
                    inventory,
                    COLUMNS + i,
                    MARGIN + i % COLUMNS * SLOT_SIZE,
                    INVENTORY_Y + i / COLUMNS * SLOT_SIZE));
        }
        for (int i = 0; i < COLUMNS; i++) {
            addSlotToContainer(new Slot(inventory, i, MARGIN + i * SLOT_SIZE, HOTBAR_Y));
        }
    }

    /** Where the first slot is. With five it is the same place as in the normal hopper. */
    public int left() {
        return CENTER_X - (slots - 1) * SLOT_SIZE / 2;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return hopper.isUseableByPlayer(player);
    }

    /** Shift-click: from the hopper into the inventory and the other way round. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = getSlot(index);
        if (!slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        boolean moved = index < slots ? mergeItemStack(stack, slots, inventorySlots.size(), true)
            : mergeItemStack(stack, 0, slots, false);
        if (!moved) return null;
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return before;
    }
}
