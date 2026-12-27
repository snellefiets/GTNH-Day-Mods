package com.snellefiets.daylib.api;

import net.minecraft.world.World;

/**
 * The contract for the mod that handles liquid in the world. It registers through {@link WorldLiquid#register}.
 * Everyone
 * else only calls {@link WorldLiquid}.
 * <ul>
 * <li>Calls come only on the server and only with at least 1 step.</li>
 * <li>{@link #isSupported} has said yes before. The other four need not check it again.</li>
 * <li>Nothing vanishes, nothing appears: every answer gives exactly the steps that really moved.</li>
 * <li>Every change wakes the liquid and its neighbours. The caller need not take care of that.</li>
 * </ul>
 * If a method is added later, it gets a default. That way an older mod keeps working.
 */
public interface IWorldLiquid {

    /** Are there partial fillings here? Also no where the chunk is missing or not released yet. */
    boolean isSupported(World world, int x, int y, int z, String name);

    /** Does this liquid move in this world at the moment? No while somebody has paused it. */
    default boolean isFlowing(World world, String name) {
        return true;
    }

    /** Steps of this liquid in this block, 0 to 8. */
    int measure(World world, int x, int y, int z, String name);

    /** Takes at most this many steps out of this block and says how many it really were. */
    int take(World world, int x, int y, int z, String name, int max);

    /** Fills only this block and returns what did not fit. */
    int insert(World world, int x, int y, int z, String name, int steps);

    /** Looks for room nearby and remembers what fits nowhere. Only returns what it does not accept. */
    int release(World world, int x, int y, int z, String name, int steps);
}
