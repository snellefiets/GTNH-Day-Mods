package com.snellefiets.daylift.client;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import codechicken.nei.api.API;

/** What NEI does not show. Only loaded if NEI is there. */
public final class HiddenItems {

    private HiddenItems() {}

    public static void hide(Block block) {
        API.hideItem(new ItemStack(block, 1, OreDictionary.WILDCARD_VALUE));
    }
}
