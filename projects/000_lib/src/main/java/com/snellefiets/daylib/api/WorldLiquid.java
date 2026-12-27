package com.snellefiets.daylib.api;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.liquid.LiquidBlocks;

/**
 * Liquid that stands in the world as a block, in steps: 8 steps are a full block, one bucket, 1,000 L.
 * <p>
 * The library does no work itself, it passes every call on to the mod that has registered. Without one, on the client
 * and wherever {@link #isSupported} says no, nothing changes and every amount comes back in full.
 * <p>
 * Liquids have the names Forge uses. Only ask on the server and only from its own thread.
 */
public final class WorldLiquid {

    public static final int STEPS_PER_BLOCK = 8;
    public static final int LITERS_PER_STEP = 125;

    public static final String WATER = "water";
    public static final String CREOSOTE = "creosote";

    private static IWorldLiquid handler;
    private static String handlerModId;

    private WorldLiquid() {}

    /**
     * Registers the mod that does the work. The first one stays, every further one gets {@code false} and a warning in
     * the log.
     */
    public static boolean register(String modId, IWorldLiquid mod) {
        if (handler != null) {
            DayLib.LOG.warn("{} wants to handle liquid in the world, but {} already does", modId, handlerModId);
            return false;
        }
        handler = mod;
        handlerModId = modId;
        DayLib.LOG.info("Liquid in the world is handled by {}", modId);
        return true;
    }

    /** Does this liquid come in partial fillings here? If not, no other method changes anything either. */
    public static boolean isSupported(World world, int x, int y, int z, String name) {
        return handler != null && world != null
            && !world.isRemote
            && block(name) != null
            && handler.isSupported(world, x, y, z, name);
    }

    /**
     * Does this liquid move in this world at the moment? While somebody has paused it, partial fillings stay as they
     * are and nothing flows after what was taken.
     */
    public static boolean isFlowing(World world, String name) {
        return handler != null && world != null
            && !world.isRemote
            && block(name) != null
            && handler.isFlowing(world, name);
    }

    /** What is in this block. Always {@link LiquidAmount#EMPTY} where there are no partial fillings. */
    public static LiquidAmount measure(World world, int x, int y, int z) {
        String name = nameAt(world, x, y, z);
        return name == null ? LiquidAmount.EMPTY : LiquidAmount.of(name, handler.measure(world, x, y, z, name));
    }

    /** Takes at most this many steps out of this block. The answer gives what really came out. */
    public static LiquidAmount take(World world, int x, int y, int z, int max) {
        String name = max <= 0 ? null : nameAt(world, x, y, z);
        return name == null ? LiquidAmount.EMPTY : LiquidAmount.of(name, handler.take(world, x, y, z, name, max));
    }

    /**
     * Fills exactly this block.
     *
     * @return steps that did not fit. They still belong to the caller.
     */
    public static int insert(World world, int x, int y, int z, String name, int steps) {
        if (steps <= 0) {
            return 0;
        }
        return isSupported(world, x, y, z, name) ? handler.insert(world, x, y, z, name, steps) : steps;
    }

    /**
     * Releases the amount into the world: it looks for room nearby and remembers what fits nowhere.
     *
     * @return 0, or everything where {@link #isSupported} says no.
     */
    public static int release(World world, int x, int y, int z, String name, int steps) {
        if (steps <= 0) {
            return 0;
        }
        return isSupported(world, x, y, z, name) ? handler.release(world, x, y, z, name, steps) : steps;
    }

    /** The block of this liquid, for water the still one. {@code null} means there is none. */
    public static Block block(String name) {
        return LiquidBlocks.block(name);
    }

    /** The liquid of this block, for water also of the flowing one. {@code null} means it is none of them. */
    public static String name(Block block) {
        return LiquidBlocks.name(block);
    }

    /** Loads no chunks. {@code null} where there is nothing or no partial filling. */
    private static String nameAt(World world, int x, int y, int z) {
        if (handler == null || world == null || world.isRemote || !world.blockExists(x, y, z)) {
            return null;
        }
        String name = name(world.getBlock(x, y, z));
        return name != null && isSupported(world, x, y, z, name) ? name : null;
    }
}
