package com.snellefiets.daycraftingstation.station;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

import com.snellefiets.daycraftingstation.storage.Choice;

/**
 * Notices on the server when the client cannot know the contents of the window, and then sends it everything. Minecraft
 * alone only sends what has changed since the last tick.
 */
final class ClientUpdates {

    /** Under the first number Tinkers itself already sends the origin of the stacks in the crafting grid. */
    private static final int ORIGIN_GRID = 0;
    static final int ORIGIN_HAND = 1;
    static final int OPEN_TAB = 2;
    static final int MAIN_CHEST = 3;

    private static final int NUMBER_KEY = 2;
    private static final int DOUBLE_CLICK = 6;
    /** Something can take this many ticks to the client and back, generously estimated. */
    private static final int TICKS_IN_TRANSIT = 20;

    private final StationContainer window;
    private final StorageSlots slots;
    private final Choices choices;
    private boolean everythingNeeded;
    private int lastSent = -TICKS_IN_TRANSIT;

    ClientUpdates(StationContainer window, StorageSlots slots, Choices choices) {
        this.window = window;
        this.slots = slots;
        this.choices = choices;
    }

    /** With the next tick. */
    void sendEverything() {
        everythingNeeded = true;
    }

    /**
     * If the server has only just sent something, this click may already have been on its way before. On the client the
     * update has then overwritten it, so the client needs everything again afterwards. And what has only just changed
     * from outside is swallowed by Minecraft during a click.
     */
    void beforeClick(int slotNumber, int mouseButton, int mode, EntityPlayer clicker) {
        boolean crossedAnUpdate = window.player.ticksExisted - lastSent < TICKS_IN_TRANSIT;
        if (crossedAnUpdate || changedFromOutside() || surprisesClient(slotNumber, mouseButton, mode, clicker)) {
            sendEverything();
        }
    }

    /** The client thinks every slot of a chest accepts everything and gives everything away. */
    private boolean surprisesClient(int slotNumber, int mouseButton, int mode, EntityPlayer clicker) {
        if (mode == DOUBLE_CLICK) return anySlotRefuses(clicker);
        StorageSlot slot = slots.at(slotNumber);
        if (slot == null) return false;
        ItemStack offered = mode == NUMBER_KEY ? inHotbar(clicker, mouseButton) : clicker.inventory.getItemStack();
        return offered != null && !slot.isItemValid(offered) || !slot.canTakeStack(clicker);
    }

    /** A double click collects from all slots. */
    private boolean anySlotRefuses(EntityPlayer clicker) {
        for (StorageSlot slot : slots.all()) if (slot.getHasStack() && !slot.canTakeStack(clicker)) return true;
        return false;
    }

    /** The index comes from the client and may be anything. */
    private static ItemStack inHotbar(EntityPlayer clicker, int index) {
        boolean exists = index >= 0 && index < InventoryPlayer.getHotbarSize();
        return exists ? clicker.inventory.getStackInSlot(index) : null;
    }

    /**
     * Has something changed since the last tick without a click by the player? For example through a hopper, a refilled
     * barrel, the button in the window or a shortcut of Bogosorter.
     */
    private boolean changedFromOutside() {
        if (window.lastSideInventoryPreferences != window.logic.getSideInventoryPreferences()) return true;
        for (int i = 0; i < window.inventorySlots.size(); i++) {
            ItemStack before = (ItemStack) window.inventoryItemStacks.get(i);
            ItemStack now = window.getSlot(i)
                .getStack();
            if (!ItemStack.areItemStacksEqual(before, now)) return true;
        }
        return false;
    }

    /** Right before Minecraft sends what has changed. */
    void rememberTime() {
        if (everythingNeeded || changedFromOutside()) lastSent = window.player.ticksExisted;
    }

    void sendIfNeeded(EntityPlayerMP player) {
        if (!everythingNeeded) return;
        everythingNeeded = false;
        player.sendContainerToPlayer(window);
        sendOrigin(player);
    }

    /**
     * Tinkers remembers what came from the chests and puts it back there on shift + click. Added to that are the open
     * tab and the main chest, as the server knows them.
     */
    private void sendOrigin(EntityPlayerMP player) {
        player.sendProgressBarUpdate(window, ORIGIN_GRID, window.logic.getSideInventoryPreferences());
        player.sendProgressBarUpdate(window, ORIGIN_HAND, window.carriedStackPrefersSideInventory ? 1 : 0);
        if (slots.storageCount() <= 1) return;
        player.sendProgressBarUpdate(window, OPEN_TAB, choices.toSend(Choice.OPEN_TAB));
        player.sendProgressBarUpdate(window, MAIN_CHEST, choices.toSend(Choice.MAIN_CHEST));
    }
}
