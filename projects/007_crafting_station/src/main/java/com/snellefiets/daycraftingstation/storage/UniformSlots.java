package com.snellefiets.daycraftingstation.storage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Does every slot of an inventory accept the same? That is how a chest differs from a machine. */
final class UniformSlots {

    /** These show whether a slot is picky: raw material, fuel, food, bucket, tool, armor, block. */
    private static final Object[] ORDINARY = { Items.iron_ingot, Items.coal, Items.redstone, Items.diamond, Items.stick,
        Items.paper, Items.book, Items.dye, Items.wheat_seeds, Items.apple, Items.bucket, Items.water_bucket,
        Items.potionitem, Items.glass_bottle, Items.arrow, Items.iron_pickaxe, Items.iron_chestplate, Items.ender_pearl,
        Blocks.cobblestone, Blocks.sand, Blocks.log, Blocks.glass };

    private UniformSlots() {}

    static boolean in(IInventory inventory) {
        List<ItemStack> accepted = new ArrayList<>();
        for (Object thing : ORDINARY) {
            ItemStack sample = thing instanceof Block block ? new ItemStack(block) : new ItemStack((Item) thing);
            boolean expected = inventory.isItemValidForSlot(0, sample);
            for (int slot = 1; slot < inventory.getSizeInventory(); slot++) {
                if (inventory.isItemValidForSlot(slot, sample) != expected) return false;
            }
            if (expected) accepted.add(sample);
        }
        // Many machines refuse everything from outside in every slot, that is the same everywhere too
        if (accepted.isEmpty()) return false;
        return !(inventory instanceof ISidedInventory sided) || anySideLetsAllThrough(sided, accepted);
    }

    /** A chest lets everything in and out on at least one side, a machine separates input and output. */
    private static boolean anySideLetsAllThrough(ISidedInventory chest, List<ItemStack> accepted) {
        for (int side = 0; side < SidedSlots.SIDES; side++) {
            if (SidedSlots.reachesAll(chest, side) && letsAllThrough(chest, accepted, side)) return true;
        }
        return false;
    }

    private static boolean letsAllThrough(ISidedInventory chest, List<ItemStack> accepted, int side) {
        for (int slot : SidedSlots.of(chest, side)) {
            for (ItemStack sample : accepted) {
                if (!chest.canInsertItem(slot, sample, side) || !chest.canExtractItem(slot, sample, side)) return false;
            }
        }
        return true;
    }
}
