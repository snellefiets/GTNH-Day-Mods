package com.snellefiets.daycreatures.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** Only the server knows all of them. */
public final class Awake {

    private Awake() {}

    /** Everybody who is in this world and awake right now. */
    public static Iterable<Entity> everybody(Level world) {
        return ((ServerLevel) world).getAllEntities();
    }
}
