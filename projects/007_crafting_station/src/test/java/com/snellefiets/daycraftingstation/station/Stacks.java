package com.snellefiets.daycraftingstation.station;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;

/** Stacks for the tests, and what is in a chest or inventory as text. */
final class Stacks {

    private Stacks() {}

    static ItemStack iron(int n) {
        return new ItemStack(Items.iron_ingot, n);
    }

    static ItemStack cobblestone(int n) {
        return new ItemStack(Blocks.cobblestone, n);
    }

    static ItemStack stick(int n) {
        return new ItemStack(Items.stick, n);
    }

    static ItemStack named(ItemStack stack, String name) {
        stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString("test", name);
        return stack;
    }

    static String contents(TileEntityChest chest) {
        List<String> all = new ArrayList<>();
        for (int i = 0; i < chest.getSizeInventory(); i++) {
            if (chest.getStackInSlot(i) != null) all.add(i + ": " + text(chest.getStackInSlot(i)));
        }
        return all.toString();
    }

    static String inventory(TestBench p) {
        List<String> all = new ArrayList<>();
        for (ItemStack stack : p.server.inventory.mainInventory) if (stack != null) all.add(text(stack));
        return all.toString();
    }

    /** The whole area including the empty places, but only the occupied ones are written down. */
    static String shownItems(TestBench p) {
        List<String> all = new ArrayList<>();
        List<String> list = p.list();
        for (int i = 0; i < list.size(); i++) if (!"nothing".equals(list.get(i))) all.add(i + ": " + list.get(i));
        return all.toString();
    }

    static String text(ItemStack stack) {
        if (stack == null) return "nothing";
        return stack.stackSize + " " + name(stack);
    }

    static String name(ItemStack stack) {
        return Item.itemRegistry.getNameForObject(stack.getItem()) + "@"
            + stack.getItemDamage()
            + (stack.hasTagCompound() ? stack.getTagCompound() : "");
    }
}
