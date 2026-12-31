package com.snellefiets.daycreatures.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;

/** The game rules the animals keep to. */
public final class Rules {

    private Rules() {}

    /** May new animals come into the world? */
    public static boolean letsAnimalsCome(Level world) {
        return ((ServerLevel) world).getGameRules()
            .get(GameRules.SPAWN_MOBS);
    }

    /** May animals change something about the blocks? */
    public static boolean letsAnimalsChange(Level world) {
        return ((ServerLevel) world).getGameRules()
            .get(GameRules.MOB_GRIEFING);
    }
}
