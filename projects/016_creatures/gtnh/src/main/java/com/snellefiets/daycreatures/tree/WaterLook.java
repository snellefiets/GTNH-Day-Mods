package com.snellefiets.daycreatures.tree;

/** What else somebody has to know who wants to swim. */
public interface WaterLook extends BlockLook {

    /** How high real water stands in this block, 0 to 1, and 0 for everything else that is {@link Kind#LIQUID}. */
    double water(int x, int y, int z);

    /** Something that lies on the water and stops whoever swims, like a lily pad. */
    boolean isAfloat(int x, int y, int z);
}
