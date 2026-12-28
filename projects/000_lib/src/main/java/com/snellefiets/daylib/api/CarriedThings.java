package com.snellefiets.daylib.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import com.snellefiets.daylib.body.CarriedItems;
import com.snellefiets.daylib.body.GuardedPlace;
import com.snellefiets.daylib.body.Places;
import com.snellefiets.daylib.body.StoredItem;

/**
 * Everything a player carries: inventory, armor and the slots of all other mods. If one of those mods fails, only its
 * own slots are left out. Only on the server, and not before postInit is over.
 */
public final class CarriedThings {

    private static final String NBT_ITEMS = "Items";
    /** Belongs to no slot, so it goes to the inventory. */
    private static final String NOWHERE = "";

    private CarriedThings() {}

    /** All groups of slots of this player, for one use. */
    public static List<GuardedPlace> places(EntityPlayerMP player) {
        return Places.of(player);
    }

    /** A copy of everything with the slots it belongs to. The player keeps it all. */
    public static NBTTagCompound save(EntityPlayerMP player) {
        NBTTagList list = new NBTTagList();
        for (StoredItem item : CarriedItems.copy(places(player))) list.appendTag(item.write());
        for (ItemStack stack : loose(player)) list.appendTag(new StoredItem(NOWHERE, 0, stack).write());
        NBTTagCompound saved = new NBTTagCompound();
        saved.setTag(NBT_ITEMS, list);
        return saved;
    }

    /**
     * Puts everything from {@link #save} back where it was. What finds its slot taken goes to the inventory, and what
     * does not fit there falls to the ground.
     */
    public static void giveBack(EntityPlayerMP player, NBTTagCompound saved) {
        NBTTagList list = saved.getTagList(NBT_ITEMS, Constants.NBT.TAG_COMPOUND);
        List<GuardedPlace> places = places(player);
        for (int i = 0; i < list.tagCount(); i++) {
            StoredItem item = StoredItem.read(list.getCompoundTagAt(i));
            if (item == null || CarriedItems.putBack(item, places, player.inventory.mainInventory)) continue;
            player.func_146097_a(item.stack, false, false);
        }
        sync(player, places);
    }

    /** Takes everything away, even cursed things and what is in a crafting grid or on the mouse. Nothing drops. */
    public static void clear(EntityPlayerMP player) {
        player.inventory.setItemStack(null);
        for (Slot slot : craftingGrids(player)) slot.putStack(null);
        // An open backpack writes its contents into the item when it is closed, so that comes first
        if (player.openContainer != player.inventoryContainer) player.closeScreen();
        List<GuardedPlace> places = places(player);
        CarriedItems.clear(places);
        sync(player, places);
    }

    /** On the mouse and in the crafting grids. */
    private static List<ItemStack> loose(EntityPlayerMP player) {
        List<ItemStack> stacks = new ArrayList<>();
        if (player.inventory.getItemStack() != null) stacks.add(player.inventory.getItemStack());
        for (Slot slot : craftingGrids(player)) stacks.add(slot.getStack());
        return stacks;
    }

    private static List<Slot> craftingGrids(EntityPlayerMP player) {
        Set<Container> containers = new LinkedHashSet<>(Arrays.asList(player.inventoryContainer, player.openContainer));
        List<Slot> filled = new ArrayList<>();
        for (Container container : containers) {
            if (container == null) continue;
            for (Object o : container.inventorySlots) {
                Slot slot = (Slot) o;
                if (slot.inventory instanceof InventoryCrafting && slot.getHasStack()) filled.add(slot);
            }
        }
        return filled;
    }

    private static void sync(EntityPlayerMP player, List<GuardedPlace> places) {
        player.inventory.markDirty();
        for (GuardedPlace place : places) place.sync();
        player.sendContainerToPlayer(player.inventoryContainer);
    }
}
