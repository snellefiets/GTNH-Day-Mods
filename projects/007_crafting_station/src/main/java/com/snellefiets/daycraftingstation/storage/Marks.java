package com.snellefiets.daycraftingstation.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;

/** What a player has put on a storage from outside to recognize it: a name and icons. Only exists on the client. */
public final class Marks {

    public static final Marks NONE = new Marks("", Collections.emptyList());

    /** Empty if there is none. */
    public final String name;
    private final List<List<ItemStack>> iconsPerMarker;

    /** @param iconsPerMarker several markers can be on one storage, each with its own icons */
    public Marks(String name, List<List<ItemStack>> iconsPerMarker) {
        this.name = name;
        this.iconsPerMarker = iconsPerMarker;
    }

    /** Those of the first marker that has any. A tab is too small for more. */
    public List<ItemStack> iconsOfFirst() {
        for (List<ItemStack> icons : iconsPerMarker) if (!icons.isEmpty()) return icons;
        return Collections.emptyList();
    }

    /** Those of all markers, each only once. */
    public List<ItemStack> icons() {
        List<ItemStack> all = new ArrayList<>();
        for (List<ItemStack> icons : iconsPerMarker) {
            for (ItemStack icon : icons) if (!contains(all, icon)) all.add(icon);
        }
        return all;
    }

    private static boolean contains(List<ItemStack> icons, ItemStack icon) {
        for (ItemStack other : icons) if (ItemKind.isSame(other, icon)) return true;
        return false;
    }
}
