package com.snellefiets.dayoutfitchest.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.item.ItemStack;

import com.snellefiets.dayoutfitchest.chest.TileOutfitChest;

/** The open window of an Outfit Chest: what is inside, and two buttons. */
public final class OutfitContainer extends Container {

    /** Numbers of the buttons, this is how they arrive at the server. */
    public static final int STORE = 0;
    public static final int TAKE = 1;

    private static final int HINT = 0;

    public final TileOutfitChest chest;
    private final DisplayInventory display;
    private int seenChanges;
    private Hint hint = Hint.NONE;
    private Hint sentHint = Hint.NONE;

    public OutfitContainer(EntityPlayer player, TileOutfitChest chest) {
        this.chest = chest;
        boolean remote = player.worldObj.isRemote;
        display = new DisplayInventory(remote);
        if (!remote) refresh();
        for (Section section : Section.values()) {
            for (int index = 0; index < section.size; index++) {
                addSlotToContainer(new DisplaySlot(display, section, index));
            }
        }
    }

    private void refresh() {
        seenChanges = chest.changes();
        display.show(chest.outfit);
    }

    public Hint hint() {
        return hint;
    }

    public boolean isEmpty() {
        for (Section section : Section.values()) {
            if (display.isUsed(section)) return false;
        }
        return true;
    }

    public boolean isUsed(Section section) {
        return display.isUsed(section);
    }

    public DisplaySlot slot(Section section, int index) {
        return (DisplaySlot) getSlot(section.cell(index));
    }

    /** A button in the window. Minecraft uses the message of the enchanting table for that. */
    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        if (!(player instanceof EntityPlayerMP mp) || !canInteractWith(player)) return false;
        if (button == STORE) {
            chest.store(mp);
            hint = Hint.NONE;
            return true;
        }
        if (button == TAKE) {
            hint = chest.take(mp) ? Hint.NONE : Hint.NO_ROOM;
            return true;
        }
        return false;
    }

    /** Runs on the server at least once per tick while the window is open. */
    @Override
    public void detectAndSendChanges() {
        if (seenChanges != chest.changes()) refresh();
        super.detectAndSendChanges();
        if (hint == sentHint) return;
        sentHint = hint;
        for (ICrafting viewer : crafters) viewer.sendProgressBarUpdate(this, HINT, hint.ordinal());
    }

    @Override
    public void updateProgressBar(int id, int value) {
        if (id == HINT && value >= 0 && value < Hint.values().length) hint = Hint.values()[value];
    }

    /** Clicks, shift-clicks, number keys and dragging: the slots are only there to look at. */
    @Override
    public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
        return null;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return null;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return player.isEntityAlive() && chest.isUseableByPlayer(player);
    }
}
