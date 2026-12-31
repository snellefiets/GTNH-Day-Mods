package com.snellefiets.daycraftingstation.storage;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** How a storage introduces itself in the window. Only exists on the client. */
public final class Tab {

    /** The number of the storage. */
    public final int number;
    public final String name;
    /** The name, as far as it fits above the chest area. */
    public final String title;
    /** Where it stands as seen from the player. */
    public final String location;
    @Nullable
    public final ItemStack picture;
    public final Marks marks;

    public Tab(int number, String name, String title, String location, @Nullable ItemStack picture, Marks marks) {
        this.number = number;
        this.name = name;
        this.title = title;
        this.location = location;
        this.picture = picture;
        this.marks = marks;
    }
}
