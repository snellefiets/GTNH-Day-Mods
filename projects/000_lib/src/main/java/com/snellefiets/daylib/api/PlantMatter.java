package com.snellefiets.daylib.api;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Marks items that come from a plant, so that a mod that works with plants accepts them without knowing their mod. */
public final class PlantMatter {

    /** The entry in the ore dictionary. */
    public static final String ORE_NAME = "daylibPlantMatter";

    private PlantMatter() {}

    /** In preInit, after the item has been registered. All its metadata count. */
    public static void mark(Item item) {
        OreDictionary.registerOre(ORE_NAME, new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
    }
}
