package com.snellefiets.daycreatures.place;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Where it rains. */
public final class Rain {

    private Rain() {}

    /** Also if somebody sits below a tree or a roof, the rain is right above them. Snow does not count. */
    public static boolean isFallingOn(Entity somebody) {
        Level world = somebody.level();
        return world.isRaining()
            && world.isRainingAt(world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, somebody.blockPosition()));
    }
}
