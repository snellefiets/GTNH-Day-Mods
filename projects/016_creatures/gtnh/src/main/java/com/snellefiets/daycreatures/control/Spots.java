package com.snellefiets.daycreatures.control;

import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** Finds room for a new animal. */
final class Spots {

    private Spots() {}

    /** The cell for its feet on the ground, with air for its head, {@link BlockLook#NOWHERE} if there is none. */
    static int ground(BlockLook look, int x, int z) {
        int feet = Shelter.surface(look, x, z);
        if (feet < BlockLook.BOTTOM) return BlockLook.NOWHERE;
        boolean isFree = look.kind(x, feet, z) == Kind.FREE && look.kind(x, feet + 1, z) == Kind.FREE;
        return isFree ? feet : BlockLook.NOWHERE;
    }
}
