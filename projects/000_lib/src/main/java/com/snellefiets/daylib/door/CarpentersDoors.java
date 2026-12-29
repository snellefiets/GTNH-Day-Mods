package com.snellefiets.daylib.door;

import java.lang.reflect.Method;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.snellefiets.daylib.DayLib;

/** Door, hatch and gate of Carpenter's Blocks. There is no jar of it to build against, so they are found by name. */
final class CarpentersDoors implements SpecialDoors.Door {

    private static final String PACKAGE = "com.carpentersblocks.";
    private static final int CLOSED = 0;

    private static boolean isBroken;

    private final Class<?> tile;
    private final Method state;

    private CarpentersDoors(String data) throws ReflectiveOperationException {
        tile = Class.forName(PACKAGE + "tileentity.TEBase");
        state = Class.forName(PACKAGE + "data." + data)
            .getMethod("getState", tile);
    }

    static void register() {
        try {
            add("blockCarpentersDoor", "Hinge");
            add("blockCarpentersHatch", "Hatch");
            add("blockCarpentersGate", "Gate");
        } catch (ReflectiveOperationException e) {
            DayLib.LOG.warn("The doors of this version of Carpenter's Blocks do not count as doors", e);
        }
    }

    private static void add(String name, String data) throws ReflectiveOperationException {
        Object block = Class.forName(PACKAGE + "util.registry.BlockRegistry")
            .getField(name)
            .get(null);
        // They can be switched off in the config of that mod
        if (block instanceof Block door) SpecialDoors.add(door, new CarpentersDoors(data));
    }

    @Override
    public boolean isClosed(World world, int x, int y, int z) {
        TileEntity entity = world.getTileEntity(x, y, z);
        try {
            return tile.isInstance(entity) && (int) state.invoke(null, entity) == CLOSED;
        } catch (ReflectiveOperationException e) {
            reportOnce(e);
            return true;
        }
    }

    private static void reportOnce(ReflectiveOperationException e) {
        if (!isBroken) DayLib.LOG.error("The doors of Carpenter's Blocks count as closed from now on", e);
        isBroken = true;
    }
}
