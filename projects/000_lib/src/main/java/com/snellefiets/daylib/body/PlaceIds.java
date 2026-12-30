package com.snellefiets.daylib.body;

/** The names of all groups of slots. They are part of every saved world and never change. */
public final class PlaceIds {

    public static final String MAIN = "main";
    public static final String ARMOR = "armor";
    public static final String TINKERS = "tconstruct";
    public static final String KNAPSACK = "knapsack";
    public static final String BAUBLES = "baubles";
    public static final String ADVENTURE_BACKPACK = "adventurebackpack";
    public static final String BACKPACK = "backpack";
    public static final String GALACTICRAFT = "galacticraft";
    public static final String COSMETIC_ARMOR = "cosmeticarmor";
    public static final String AETHER = "aether";

    // Slots with a meaning of their own
    /** Backhand appends the off hand to the slots of {@link #MAIN}. */
    public static final int OFF_HAND_SLOT = 36;
    /** The slot of {@link #TINKERS} for the knapsack, its contents are {@link #KNAPSACK}. */
    public static final int TINKERS_KNAPSACK_SLOT = 2;

    private PlaceIds() {}
}
