package com.snellefiets.daylib.door;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import cpw.mods.fml.common.Loader;

/** Doors that are none for Minecraft. The mods they are from know whether they are closed. */
public final class SpecialDoors {

    /** Only asked for blocks that have been added. */
    public interface Door {

        boolean isClosed(World world, int x, int y, int z);
    }

    private static final Map<Block, Door> DOORS = new IdentityHashMap<>();

    private SpecialDoors() {}

    public static void register() {
        if (Loader.isModLoaded("CarpentersBlocks")) CarpentersDoors.register();
        if (Loader.isModLoaded("Thaumcraft")) ArcaneDoor.register();
    }

    static void add(Block block, Door door) {
        DOORS.put(block, door);
    }

    /** @return {@code null} if it is an ordinary block */
    public static Door of(Block block) {
        return DOORS.get(block);
    }
}
