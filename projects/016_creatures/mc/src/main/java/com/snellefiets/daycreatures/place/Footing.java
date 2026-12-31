package com.snellefiets.daycreatures.place;

import net.minecraft.world.entity.Entity;

import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** What a small animal stands in and on. */
public final class Footing {

    // From its feet, in blocks
    private static final double BELOW = -0.01;
    private static final double AROUND = 0.1;

    private Footing() {}

    /** On the bottom of shallow water Minecraft takes so small an animal for dry, and it would drown there. */
    public static boolean isInLiquid(Entity animal, BlockLook look) {
        return animal.isInWater() || at(animal, look, AROUND) == Kind.LIQUID;
    }

    /** Or in quicksand. There it cannot walk. */
    public static boolean isInTheMud(Entity animal, BlockLook look) {
        return at(animal, look, BELOW) == Kind.SOFT;
    }

    private static Kind at(Entity animal, BlockLook look, double up) {
        return look.kind(
            (int) Math.floor(animal.getX()),
            (int) Math.floor(animal.getY() + up),
            (int) Math.floor(animal.getZ()));
    }
}
