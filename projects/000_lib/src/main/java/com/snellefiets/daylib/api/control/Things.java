package com.snellefiets.daylib.api.control;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/** The names of things. All parts of the world call the same thing the same, and nobody learns the name of a player. */
public final class Things {

    public static final String PLAYER = "player";
    private static final char BEFORE_ID = '-';
    /** So much of its id is enough to tell one from another. */
    private static final int ID_LENGTH = 6;

    /** In the order in which they were seen since the game was started. */
    private static final List<UUID> PLAYERS = new ArrayList<>();

    private Things() {}

    /**
     * A name that stays the same after the entity was saved and loaded again. Humans are only numbered, and a player
     * whom a mod steers is what that mod says.
     *
     * @param kind as in {@link Sight#kind}
     */
    public static String nameOf(String kind, Entity entity) {
        if (isPlayed(entity)) return PLAYER + BEFORE_ID + number(entity.getUniqueID());
        return (entity instanceof SteeredPlayer steered ? steered.thingKind() : kind) + BEFORE_ID + id(entity);
    }

    /** Whether a human plays it. */
    public static boolean isPlayed(Entity entity) {
        return entity instanceof EntityPlayer && !(entity instanceof SteeredPlayer);
    }

    private static int number(UUID player) {
        if (!PLAYERS.contains(player)) PLAYERS.add(player);
        return PLAYERS.indexOf(player) + 1;
    }

    private static String id(Entity entity) {
        return entity.getUniqueID()
            .toString()
            .substring(0, ID_LENGTH);
    }

    /** @return {@code null} if there is nobody of this name in this world right now */
    public static Entity find(World world, String thing) {
        boolean isPlayer = thing.startsWith(PLAYER + BEFORE_ID);
        for (Object o : isPlayer ? world.playerEntities : world.loadedEntityList) {
            Entity entity = (Entity) o;
            if (entity.isDead || isPlayer != isPlayed(entity)) continue;
            if (isPlayer ? thing.equals(nameOf(PLAYER, entity)) : thing.endsWith(BEFORE_ID + id(entity))) return entity;
        }
        return null;
    }
}
