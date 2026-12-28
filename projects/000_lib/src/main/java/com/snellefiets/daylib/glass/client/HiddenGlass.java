package com.snellefiets.daylib.glass.client;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import codechicken.nei.api.API;

/** Without a mod that explains something, NEI does not show the glass. Only loaded if NEI is there. */
public final class HiddenGlass {

    private HiddenGlass() {}

    public static void hide(Item glass) {
        API.hideItem(new ItemStack(glass));
    }
}
