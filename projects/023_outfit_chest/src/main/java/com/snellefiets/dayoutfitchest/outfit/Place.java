package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** A group of slots on the player, for example the armor or the slots of one mod. Only used on the server. */
public abstract class Place {

    /** Part of every saved world, says which group a stored item came from. */
    public final String id;

    protected Place(String id) {
        this.id = id;
    }

    public abstract int slotCount(EntityPlayer player);

    @Nullable
    public abstract ItemStack get(EntityPlayer player, int slot);

    /** Also tells the item that it is being put on or taken off, if the mod wants that. */
    public abstract void set(EntityPlayer player, int slot, @Nullable ItemStack stack);

    /** Cursed things stay on. */
    public boolean canTakeOff(EntityPlayer player, ItemStack stack) {
        return true;
    }

    /** Tells the player's side about the changes, for mods that do not do that on their own. */
    public void sync(EntityPlayerMP player) {}
}
