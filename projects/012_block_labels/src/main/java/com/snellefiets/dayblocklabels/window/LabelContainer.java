package com.snellefiets.dayblocklabels.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.snellefiets.dayblocklabels.label.InscriptionChange;
import com.snellefiets.dayblocklabels.label.Label;
import com.snellefiets.dayblocklabels.label.LabelLayout;
import com.snellefiets.dayblocklabels.label.TileLabel;

/**
 * The open window of a label. It only holds the player's inventory. The three items of the label are pictures and
 * not slots, so an item can never come out of them.
 */
public final class LabelContainer extends Container {

    /** Height of the part with the settings, below it the inventory as in every chest. */
    public static final int TOP_HEIGHT = 138;

    private static final double MAX_DISTANCE = 8;
    private static final int INVENTORY_TOP = TOP_HEIGHT + 14;
    private static final int HOTBAR_TOP = TOP_HEIGHT + 72;
    private static final int MAIN_SLOTS = 27;

    public final TileLabel tile;
    public final int side;
    /** On the client a new one arrives with every change, there only {@link #label()} counts. */
    private final Label opened;

    public LabelContainer(InventoryPlayer inventory, TileLabel tile, int side) {
        this.tile = tile;
        this.side = side;
        opened = tile.label(side);
        for (int i = 0; i < MAIN_SLOTS; i++) {
            addSlotToContainer(new Slot(inventory, 9 + i, 8 + i % 9 * 18, INVENTORY_TOP + i / 9 * 18));
        }
        for (int column = 0; column < 9; column++) {
            addSlotToContainer(new Slot(inventory, column, 8 + column * 18, HOTBAR_TOP));
        }
    }

    /** @return {@code null} if it is gone */
    public Label label() {
        return tile.label(side);
    }

    /**
     * Only the server asks this, every tick. If the answer is no, Minecraft closes the window and gives back the
     * item on the mouse.
     */
    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return !tile.isInvalid() && player.worldObj.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) == tile
            && label() == opened
            && player.getDistanceSq(tile.xCoord + 0.5, tile.yCoord + 0.5, tile.zCoord + 0.5)
                <= MAX_DISTANCE * MAX_DISTANCE;
    }

    /** A button. It has this name because Minecraft made the message for the enchanting table. */
    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        LabelSetting setting = LabelSetting.of(button);
        if (setting == null || !canInteractWith(player)) return false;
        int value = setting.value(button);
        switch (setting) {
            case POSITION:
                tile.setPosition(opened, value);
                break;
            case SIZE:
                tile.setSize(opened, value);
                break;
            case ROTATION:
                tile.rotate(opened);
                break;
            case WOOD:
                tile.setWood(opened, value);
                break;
        }
        return true;
    }

    /** Only the client asks for it, because the place of a slot only matters for drawing and clicking. */
    public void moveInventory(int down) {
        for (int i = 0; i < inventorySlots.size(); i++) {
            int top = i < MAIN_SLOTS ? INVENTORY_TOP + i / 9 * 18 : HOTBAR_TOP;
            getSlot(i).yDisplayPosition = top + down;
        }
    }

    public void changeInscription(EntityPlayer player, InscriptionChange change, String text) {
        if (canInteractWith(player)) tile.changeInscription(opened, change, text);
    }

    /** @param stack {@code null} removes the item */
    public void setItem(EntityPlayer player, int slot, ItemStack stack) {
        if (slot < 0 || slot >= LabelLayout.MAX_ITEMS || !canInteractWith(player)) return;
        // This is how an item arrives that the server does not know
        if (stack != null && stack.getItem() == null) return;
        tile.setItem(opened, slot, stack);
    }

    /** Shift-click: there is no target, the item stays where it is. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return null;
    }
}
