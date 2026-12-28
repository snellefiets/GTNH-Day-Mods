package com.snellefiets.daylib.api;

import net.minecraft.entity.EntityLiving;

import com.snellefiets.daylib.monster.MonsterProtection;

/**
 * Keeps a monster the way your mod has made it. Otherwise other mods turn some of them into champions, give them
 * exploding arrows or call more of them.
 */
public final class OwnMonsters {

    private OwnMonsters() {}

    /**
     * Call this before the monster is in the world, later is too late. It lasts as long as the monster does, and the
     * monster never disappears by itself anymore. Only on the server.
     */
    public static void protect(EntityLiving monster) {
        MonsterProtection.mark(monster);
    }
}
