package com.snellefiets.daycreatures.tree;

/** What else somebody has to know who wants to plant a tree. */
public interface SiteLook extends BlockLook {

    /** A young tree. */
    boolean isSeedling(int x, int y, int z);

    /** Something only people make: machines, planks, glass, cobblestone, torches, fields. */
    boolean isBuilt(int x, int y, int z);
}
