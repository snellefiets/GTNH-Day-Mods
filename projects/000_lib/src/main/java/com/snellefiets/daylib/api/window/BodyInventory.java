package com.snellefiets.daylib.api.window;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daylib.body.Places;

/**
 * All slots of one player as one inventory: inventory, armor and the slots of all other mods. The server works on the
 * player's own things with {@link #of}, the other side shows a copy with {@link #mirror}.
 *
 * {@link #setInventorySlotContents} does not ask whether that is allowed. Without a window, check
 * {@link #isItemValidForSlot}, {@link #canTakeOff} and {@link #stackLimit} first, and call {@link #markDirty}
 * afterwards.
 */
public abstract class BodyInventory implements IInventory {

    private static final String NAME = "daylib.body";
    private static final int FULL_STACK = 64;

    private final List<BodySlotId> slots;

    BodyInventory(List<BodySlotId> slots) {
        this.slots = Collections.unmodifiableList(new ArrayList<>(slots));
    }

    /**
     * The slots of this player, only on the server. Keep it as long as the window is open, so that a mod that does not
     * work is logged only once. What cannot be put on falls to the feet of the owner.
     */
    public static BodyInventory of(EntityPlayerMP owner) {
        return new PlayerBodyInventory(Places.of(owner), stack -> owner.func_146097_a(stack, false, false));
    }

    /** A plain copy for the side that only shows the window, with the list the server has sent. */
    public static BodyInventory mirror(List<BodySlotId> slots) {
        return new MirrorBodyInventory(slots);
    }

    /** The number of a slot in this inventory is its position in this list. */
    public final List<BodySlotId> slots() {
        return slots;
    }

    /** @return -1 if the player does not have this slot */
    public final int indexOf(String place, int slot) {
        return slots.indexOf(new BodySlotId(place, slot));
    }

    /** No for cursed things. Yes for an empty slot. */
    public abstract boolean canTakeOff(int index);

    /** How many items this slot takes at most. */
    public abstract int stackLimit(int index);

    /** Whether the knapsack or something inside it is there. */
    final boolean holdsKnapsackThings() {
        for (int i = 0; i < slots.size(); i++) {
            if (BodyLayout.isKnapsack(slots.get(i)) && getStackInSlot(i) != null) return true;
        }
        return false;
    }

    @Override
    public final int getSizeInventory() {
        return slots.size();
    }

    @Nullable
    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        return null;
    }

    @Override
    public String getInventoryName() {
        return NAME;
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return FULL_STACK;
    }

    /** Who may use it is up to the window. */
    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}
}
