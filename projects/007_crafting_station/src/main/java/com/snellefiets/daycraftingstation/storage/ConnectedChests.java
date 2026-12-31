package com.snellefiets.daycraftingstation.storage;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

/** The combined storage on the server. Every slot is a real slot of a real chest, there are no copies. */
public final class ConnectedChests extends CombinedStorage {

    private final List<Storage> storages;
    private final List<RealSlot> realSlots;
    /** Has something happened that the client cannot know? */
    private boolean mismatch;
    /**
     * Drawers and barrels refill their slot at once, here that is only visible in the next tick. Otherwise, anyone who
     * empties a slot and looks again would take another stack right away.
     */
    private final boolean[] emptied;
    /** null = nobody wants to know what is in the drawers and barrels. */
    @Nullable
    private BulkWatch watch;

    private ConnectedChests(Layout layout, List<Storage> storages, List<RealSlot> realSlots) {
        super(layout);
        this.storages = storages;
        this.realSlots = realSlots;
        this.emptied = new boolean[realSlots.size()];
    }

    /** null = there is nothing around it. */
    @Nullable
    public static ConnectedChests find(World world, int x, int y, int z, EntityPlayer player) {
        StorageList list = around(world, x, y, z, player);
        Part[] parts = list.parts();
        if (parts.length == 0) return null;
        // A single chest is always shown completely, and everything goes into it
        boolean single = parts.length == 1;
        int openTab = single ? 0 : StationMemory.number(player, x, y, z, Choice.OPEN_TAB, parts);
        int mainChest = single ? 0 : StationMemory.number(player, x, y, z, Choice.MAIN_CHEST, parts);
        return new ConnectedChests(list.layout(openTab, mainChest), list.storages(), list.slots());
    }

    /** Up to 26 blocks of any mod answer here. If one of them fails, it is left out and the window still opens. */
    private static StorageList around(World world, int x, int y, int z, EntityPlayer player) {
        StorageSearch search = new StorageSearch(world, x, y, z, player);
        StorageList list = new StorageList();
        for (Offset place : StorageSearch.AROUND) {
            try {
                Storage storage = search.visit(place);
                if (storage != null) list.add(storage);
            } catch (RuntimeException | LinkageError foreign) {
                Block block = world.getBlock(x + place.x, y + place.y, z + place.z);
                String name = Block.blockRegistry.getNameForObject(block);
                ErrorLog.once("The Crafting Station leaves out a block that fails", name, foreign);
            }
        }
        list.sort();
        return list;
    }

    /** Tells what is really in the drawers and barrels, now and whenever it changes. */
    public void reportBulkContents(Consumer<List<Pile>> listener) {
        watch = new BulkWatch(storages, listener);
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        for (Storage storage : storages) if (!storage.isUsable(player)) return false;
        return true;
    }

    @Override
    public boolean takeMismatch() {
        boolean was = mismatch;
        mismatch = false;
        return was;
    }

    @Override
    public void insertIntoBulk(int number, ItemStack stack, Compartments allowed) {
        mismatch = true;
        if (storages.get(number) instanceof BulkStorage bulk) bulk.insert(stack, allowed);
    }

    @Override
    public void refill() {
        Arrays.fill(emptied, false);
        if (watch != null) watch.tick();
    }

    /** A barrel always hands out the same stack and changes it later. A copy, so that nobody keeps that one. */
    @Nullable
    @Override
    public ItemStack getStackInSlot(int slot) {
        if (emptied[slot]) return null;
        ItemStack current = realSlots.get(slot)
            .contents();
        return isBulk(slot) ? ItemStack.copyItemStack(current) : current;
    }

    @Nullable
    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack current = getStackInSlot(slot);
        if (current == null) return null;
        if (isBulk(slot)) {
            mismatch = true;
            emptied[slot] = amount >= current.stackSize;
        }
        return realSlots.get(slot)
            .take(amount);
    }

    /**
     * The shortcuts of Bogosorter put a copy somewhere else and then write the rest into the slot. In a drawer or
     * barrel that means: what is missing has been taken out.
     */
    @Override
    public void setInventorySlotContents(int slot, @Nullable ItemStack stack) {
        if (!isBulk(slot)) {
            realSlots.get(slot)
                .set(stack);
            return;
        }
        ItemStack current = getStackInSlot(slot);
        if (current == null) return;
        int rest = stack == null ? 0 : stack.stackSize;
        if (rest < current.stackSize) decrStackSize(slot, current.stackSize - rest);
    }

    @Override
    public void changed(int slot) {
        realSlots.get(slot)
            .changed();
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return realSlots.get(slot)
            .canInsert(stack);
    }

    @Override
    public boolean canExtract(int slot) {
        return !emptied[slot] && realSlots.get(slot)
            .canExtract();
    }

    @Override
    public String getInventoryName() {
        return NAME;
    }
}
