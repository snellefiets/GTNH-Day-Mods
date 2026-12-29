package com.snellefiets.daycraftingstation.station;

import java.util.Collections;
import java.util.List;
import java.util.function.IntConsumer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.storage.Choice;
import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.StationMemory;
import com.snellefiets.daycraftingstation.storage.Tab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import tconstruct.tools.gui.ChestSlot;

/**
 * The open window of the station, on server and client. Both sides calculate every click and have to get the same
 * result, because Minecraft sends no single slots afterwards.
 */
public final class StationContainer extends GridContainer {

    /** Before it come the result, the crafting grid and the inventory. */
    public static final int FIRST_STORAGE_SLOT = FIRST_INVENTORY_SLOT + INVENTORY_SIZE;

    private static final int CLICK = 0;
    private static final int SHIFT_CLICK = 1;

    @Nullable
    private final CombinedStorage storage;
    private final StorageSlots slots;
    private final StorageFiller filler;
    private final Choices choices;
    private final ClientUpdates updates;
    private boolean inClick;
    /** Is something being inserted from the player's own inventory right now and not from the crafting grid? */
    private boolean fromInventory;

    StationContainer(InventoryPlayer playerInventory, StationStandIn station, int x, int y, int z) {
        super(playerInventory, station, x, y, z);
        storage = station.storage();
        slots = new StorageSlots(inventorySlots, storage == null ? 0 : storage.storageCount(), logic.slotCount);
        filler = new StorageFiller(storage, slots);
        choices = storage == null ? new Choices(CombinedStorage.NONE, CombinedStorage.NONE)
            : new Choices(storage.layout.openTab, storage.layout.mainChest);
        updates = new ClientUpdates(this, slots, choices);
        // On the client the slots are still empty, there the contents come with putStacksInSlots
        if (!player.worldObj.isRemote) filler.rememberInitialKinds();
        // If all are visible, the server has already sorted them
        if (openTab() != CombinedStorage.NONE) updateList();
    }

    /** Already runs while Tinkers builds the window. Our own fields do not exist yet at that point. */
    @Override
    protected Slot addSlotToContainer(Slot slot) {
        if (slot instanceof ChestSlot && slot.inventory instanceof CombinedStorage combined) {
            return super.addSlotToContainer(new StorageSlot(combined, slot.getSlotIndex()));
        }
        return super.addSlotToContainer(slot);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void putStacksInSlots(ItemStack[] contents) {
        super.putStacksInSlots(contents);
        filler.rememberInitialKinds();
    }

    /** What the client writes on the tabs, empty with at most one chest. */
    public List<Tab> tabs() {
        return hasSeveral() ? storage.tabs() : Collections.emptyList();
    }

    /** With a single chest there is nothing to choose. */
    private boolean hasSeveral() {
        return slots.storageCount() > 1;
    }

    /** Only this storage is visible, {@link CombinedStorage#NONE} = all together. */
    public int openTab() {
        return choices.get(Choice.OPEN_TAB);
    }

    /** What belongs nowhere else goes here, {@link CombinedStorage#NONE} = stays where it is. */
    public int mainChest() {
        return choices.get(Choice.MAIN_CHEST);
    }

    public List<StorageSlot> slots(int number) {
        return slots.of(number);
    }

    /** Is it a drawer or barrel? */
    public boolean isBulk(int number) {
        return storage != null && storage.isBulkStorage(number);
    }

    /** Only on the client: this is how the server learns what the player chooses. */
    public void connect(IntConsumer sender) {
        choices.connect(sender);
    }

    /** Only on the client. Afterwards Tinkers has to lay out the chest area again. */
    public void selectTab(int number) {
        choices.choose(Choice.OPEN_TAB, number);
        updateList();
    }

    /** Only on the client. */
    public void selectMainChest(int number) {
        choices.choose(Choice.MAIN_CHEST, number);
    }

    /**
     * On the server, what the client has chosen. It is the message from the buttons on the enchanting table, because
     * that one stays in line with the clicks. A message of our own could overtake a click.
     */
    @Override
    public boolean enchantItem(EntityPlayer clicker, int code) {
        Choice choice = hasSeveral() ? choices.accept(code, slots.storageCount()) : null;
        if (choice == null) return false;
        int number = choices.get(choice);
        CombinedStorage.Part part = number == CombinedStorage.NONE ? null : storage.layout.parts[number];
        StationMemory.remember(clicker, logic.xCoord, logic.yCoord, logic.zCoord, choice, part);
        return false;
    }

    private void updateList() {
        storage.show(openTab());
        slots.show(openTab());
        logic.slotCount = slots.visible();
    }

    /** Appends slots to the list that now have something in them. Returns whether there was one. */
    public boolean showNewlyFilled() {
        // In the view of a single chest the empty ones are already visible
        if (openTab() != CombinedStorage.NONE || !slots.appendNewlyFilled()) return false;
        logic.slotCount = slots.visible();
        return true;
    }

    /** For shift + click and the button that puts things back. From the inventory it goes into the open chest. */
    @Override
    protected boolean mergeItemStack(ItemStack stack, int first, int end, boolean fromBack) {
        if (first != FIRST_STORAGE_SLOT) return super.mergeItemStack(stack, first, end, fromBack);
        int initialSize = stack.stackSize;
        if (fromInventory && openTab() != CombinedStorage.NONE) {
            filler.insert(openTab(), stack);
        } else {
            filler.bringHome(stack, mainChest());
        }
        return stack.stackSize < initialSize;
    }

    /** For the result of a recipe. */
    @Override
    protected boolean mergeItemStackRefill(ItemStack stack, int first, int end, boolean fromBack) {
        if (first != FIRST_STORAGE_SLOT) return super.mergeItemStackRefill(stack, first, end, fromBack);
        int initialSize = stack.stackSize;
        filler.fillUp(stack);
        return stack.stackSize < initialSize;
    }

    @Override
    public ItemStack slotClick(int slotNumber, int mouseButton, int mode, EntityPlayer clicker) {
        boolean alreadyInClick = inClick;
        if (!alreadyInClick && !player.worldObj.isRemote) {
            updates.beforeClick(slotNumber, mouseButton, mode, clicker);
        }
        inClick = true;
        try {
            return click(slotNumber, mouseButton, mode, clicker);
        } finally {
            inClick = alreadyInClick;
        }
    }

    /**
     * Minecraft compares the reply between client and server. The client never knows exactly how much is in a drawer,
     * so there is no reply for that. Instead the server always sends everything afterwards.
     */
    @Nullable
    private ItemStack click(int slotNumber, int mouseButton, int mode, EntityPlayer clicker) {
        StorageSlot slot = slots.bulkAt(slotNumber);
        if (slot == null) {
            ItemStack reply = super.slotClick(slotNumber, mouseButton, mode, clicker);
            if (mode != SHIFT_CLICK || !mayEndInBulk(slotNumber)) return reply;
            updates.sendEverything();
            return null;
        }
        updates.sendEverything();
        ItemStack held = clicker.inventory.getItemStack();
        if (mode == CLICK && held != null) {
            insertHeld(slot, held, mouseButton, clicker.inventory);
        } else {
            super.slotClick(slotNumber, mouseButton, mode, clicker);
        }
        return null;
    }

    private boolean mayEndInBulk(int slotNumber) {
        if (slotNumber <= RESULT || slotNumber >= FIRST_STORAGE_SLOT) return false;
        boolean intoOpenTab = isInInventory(slotNumber) && openTab() != CombinedStorage.NONE;
        return isBulk(intoOpenTab ? openTab() : mainChest());
    }

    /**
     * Left button: everything, right button: one. This is also how the plus in NEI puts back what it took too much of.
     */
    private void insertHeld(StorageSlot slot, ItemStack held, int mouseButton, InventoryPlayer playerInventory) {
        filler.insertByHand(slot, held, mouseButton == 0 ? held.stackSize : 1);
        if (held.stackSize > 0) return;
        playerInventory.setItemStack(null);
        carriedStackPrefersSideInventory = false;
    }

    /** Shift + click. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer clicker, int slotNumber) {
        StorageSlot slot = slots.bulkAt(slotNumber);
        if (slot != null) return takeFromBulk(slot, clicker);
        fromInventory = isInInventory(slotNumber);
        try {
            return super.transferStackInSlot(clicker, slotNumber);
        } finally {
            fromInventory = false;
        }
    }

    /** One stack per click. It is only taken out once it is clear how much fits elsewhere. */
    @Nullable
    private ItemStack takeFromBulk(StorageSlot slot, EntityPlayer clicker) {
        if (!slot.getHasStack()) return null;
        ItemStack before = slot.getStack()
            .copy();
        ItemStack rest = before.copy();
        moveToCraftingGrid(rest);
        moveToPlayerInventory(rest);
        int amount = before.stackSize - rest.stackSize;
        if (amount <= 0) return null;
        slot.decrStackSize(amount);
        slot.onPickupFromSlot(clicker, rest);
        return before;
    }

    /**
     * False means: client and server got different results. Minecraft then sends the slots once, but not the origin,
     * and it does not remember either what the client knows now.
     */
    @Override
    public void setPlayerIsPresent(EntityPlayer clicker, boolean present) {
        super.setPlayerIsPresent(clicker, present);
        if (!present) updates.sendEverything();
    }

    /**
     * Runs every tick, after every click and, because of Tinkers, also in the middle of one. Nothing goes out in the
     * middle of a click: the client is already further along and would otherwise keep the intermediate state.
     */
    @Override
    public void detectAndSendChanges() {
        if (inClick) return;
        if (!(player instanceof EntityPlayerMP playerMP)) return;
        if (playerMP.isChangingQuantityOnly) {
            // Client and server agree. Otherwise Tinkers would send the origin anyway.
            lastSideInventoryPreferences = logic.getSideInventoryPreferences();
            super.detectAndSendChanges();
            return;
        }
        if (storage != null) storage.refill();
        if (storage != null && storage.takeMismatch()) updates.sendEverything();
        if (filler.takeRefused()) updates.sendEverything();
        updates.rememberTime();
        super.detectAndSendChanges();
        updates.sendIfNeeded(playerMP);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int number, int value) {
        switch (number) {
            case ClientUpdates.ORIGIN_HAND -> carriedStackPrefersSideInventory = value != 0;
            case ClientUpdates.OPEN_TAB -> choices.reportAgainIfDifferent(Choice.OPEN_TAB, value);
            case ClientUpdates.MAIN_CHEST -> choices.reportAgainIfDifferent(Choice.MAIN_CHEST, value);
            default -> super.updateProgressBar(number, value);
        }
    }
}
