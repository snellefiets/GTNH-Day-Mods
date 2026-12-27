package com.snellefiets.daydiningtable.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.snellefiets.daydiningtable.food.Meal;
import com.snellefiets.daydiningtable.food.Menu;
import com.snellefiets.daydiningtable.food.PlayerDiner;
import com.snellefiets.daydiningtable.network.MealStatus;
import com.snellefiets.daydiningtable.network.Network;
import com.snellefiets.daydiningtable.table.TileDiningTable;

/**
 * The open window of a table: its 27 slots at the top, below them the strip for eating, the inventory at the bottom.
 * Every player at the table has their own and eats on their own.
 */
public final class TableContainer extends Container {

    /** Numbers of the buttons, this is how they arrive at the server. */
    public static final int EAT = 0;
    public static final int STOP = 1;

    /** The strip starts below the three rows of the chest and moves the inventory down by its height. */
    public static final int STRIP_TOP = 71;
    public static final int STRIP_HEIGHT = 46;

    private static final int COLUMNS = 9;
    private static final int ROWS = 3;
    private static final int SLOT_SIZE = 18;
    private static final int MARGIN = 8;
    private static final int CHEST_INVENTORY_TOP = 85;
    private static final int CHEST_HOTBAR_TOP = 143;
    private static final int INVENTORY_TOP = CHEST_INVENTORY_TOP + STRIP_HEIGHT;
    private static final int HOTBAR_TOP = CHEST_HOTBAR_TOP + STRIP_HEIGHT;

    public final TileDiningTable table;
    /** Only on the player's side: what the server reported last. */
    public MealStatus status = new MealStatus();

    private final EntityPlayer player;
    private final Meal meal;

    public TableContainer(EntityPlayer player, TileDiningTable table) {
        this.player = player;
        this.table = table;
        this.meal = new Meal(table, new PlayerDiner(player));
        InventoryPlayer inventory = player.inventory;
        for (int i = 0; i < TileDiningTable.SLOTS; i++) {
            addSlotToContainer(
                new FoodSlot(table, i, MARGIN + i % COLUMNS * SLOT_SIZE, SLOT_SIZE + i / COLUMNS * SLOT_SIZE));
        }
        for (int i = 0; i < ROWS * COLUMNS; i++) {
            addSlotToContainer(
                new Slot(
                    inventory,
                    COLUMNS + i,
                    MARGIN + i % COLUMNS * SLOT_SIZE,
                    INVENTORY_TOP + i / COLUMNS * SLOT_SIZE));
        }
        for (int i = 0; i < COLUMNS; i++) {
            addSlotToContainer(new Slot(inventory, i, MARGIN + i * SLOT_SIZE, HOTBAR_TOP));
        }
    }

    /** A button in the window. Minecraft uses the message of the enchanting table for that. */
    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        switch (button) {
            case EAT -> meal.start();
            case STOP -> meal.stop();
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Runs on the server at least once per tick while the window is open. */
    @Override
    public void detectAndSendChanges() {
        if (player instanceof EntityPlayerMP playerOnServer) {
            meal.tick();
            if (meal.hasNews()) sendStatus(playerOnServer);
        }
        super.detectAndSendChanges();
    }

    private void sendStatus(EntityPlayerMP playerOnServer) {
        Network.CHANNEL.sendTo(new MealStatus(windowId, meal), playerOnServer);
        meal.newsSent();
    }

    /** Whoever dies stops eating. */
    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return player.isEntityAlive() && table.isUseableByPlayer(player);
    }

    /** Shift-click: from the table into the inventory, and food from there into the table. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = getSlot(index);
        if (!slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        boolean fromTable = index < TileDiningTable.SLOTS;
        if (!fromTable && !Menu.isFood(stack)) return null;
        boolean moved = fromTable ? mergeItemStack(stack, TileDiningTable.SLOTS, inventorySlots.size(), true)
            : mergeItemStack(stack, 0, TileDiningTable.SLOTS, false);
        if (!moved) return null;
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return before;
    }
}
