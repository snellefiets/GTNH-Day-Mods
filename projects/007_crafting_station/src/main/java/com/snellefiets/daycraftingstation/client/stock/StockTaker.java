package com.snellefiets.daycraftingstation.client.stock;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.station.StationContainer;
import com.snellefiets.daycraftingstation.storage.StorageMirror;

/** Goes through the inventory and a window, and writes down what is there. */
final class StockTaker {

    /** In windows of ModularUI, as GregTech has them. A slot for the result of a recipe is a class of its own there. */
    private static final String[] SLOTS_OF_MACHINES = { "com.gtnewhorizons.modularui.common.internal.wrapper.BaseSlot",
        "com.cleanroommc.modularui.widgets.slot.ModularSlot" };
    private static final String BACKPACK = "de.eydamos.backpack.";

    private final EntityPlayer player;
    private final Stock stock = new Stock();
    /** Anything can always be taken from it. */
    private final Slot plainSlot;
    /** Some windows show the same slot twice. */
    private final Set<ItemStack> seen = Collections.newSetFromMap(new IdentityHashMap<>());

    private StockTaker(EntityPlayer player) {
        this.player = player;
        plainSlot = new Slot(player.inventory, 0, 0, 0);
    }

    /** @param window null = only the inventory */
    static Stock take(EntityPlayer player, @Nullable GuiContainer window) {
        StockTaker taker = new StockTaker(player);
        for (ItemStack stack : player.inventory.mainInventory) taker.add(stack);
        if (window != null) taker.addWindow(window);
        return taker.stock;
    }

    private void add(@Nullable ItemStack stack) {
        if (stack != null && seen.add(stack)) stock.add(stack);
    }

    private void addWindow(GuiContainer window) {
        // Armor does not count, and the slots of the creative inventory are never empty
        if (window instanceof GuiInventory || window instanceof GuiContainerCreative) return;
        Container container = window.inventorySlots;
        if (container instanceof StationContainer station) {
            addStation(station);
            return;
        }
        for (Slot slot : container.inventorySlots) if (counts(container, slot)) add(slot.getStack());
    }

    /** Through its storage and not through its slots, because those only show the open tab. */
    private void addStation(StationContainer station) {
        for (Slot slot : station.inventorySlots) if (slot.inventory == station.craftMatrix) add(slot.getStack());
        if (station.storage instanceof StorageMirror storage) storage.forEachPile(stock::add);
    }

    private boolean counts(Container container, Slot slot) {
        ItemStack stack = slot.getStack();
        if (stack == null || slot.inventory == player.inventory || !canTakeFrom(slot)) return false;
        if (isWornBackpack(container, slot)) return false;
        return slot.isItemValid(stack) || isOutput(slot);
    }

    /**
     * Not from a slot that only shows an item, such as a filter. A mod that sorts inventories sometimes forbids it for
     * all slots at once, then the answer says nothing about this one.
     */
    private boolean canTakeFrom(Slot slot) {
        return slot.canTakeStack(player) || !plainSlot.canTakeStack(player);
    }

    /**
     * Such a slot accepts nothing, but what lies in it is really there. In other slots that accept nothing it may only
     * be the preview of a recipe.
     */
    private static boolean isOutput(Slot slot) {
        if (slot instanceof SlotFurnace) return true;
        String type = slot.getClass()
            .getName();
        for (String machine : SLOTS_OF_MACHINES) if (type.equals(machine)) return true;
        return false;
    }

    /** Other mods show the worn backpack beside an inventory. The plus of NEI takes nothing out of it there. */
    private static boolean isWornBackpack(Container container, Slot slot) {
        return comesFrom(slot.getClass(), BACKPACK) && !comesFrom(container.getClass(), BACKPACK);
    }

    private static boolean comesFrom(Class<?> type, String origin) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            String name = c.getName();
            if (name.startsWith(origin)) return true;
        }
        return false;
    }
}
