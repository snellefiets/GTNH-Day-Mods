package com.snellefiets.daylib.door;

import thaumcraft.common.blocks.BlockArcaneDoor;
import thaumcraft.common.config.ConfigBlocks;

/** The Arcane Door, which belongs to its owner. Must not be touched if Thaumcraft is missing. */
final class ArcaneDoor {

    private ArcaneDoor() {}

    static void register() {
        if (!(ConfigBlocks.blockArcaneDoor instanceof BlockArcaneDoor door)) return;
        SpecialDoors.add(door, (world, x, y, z) -> !door.isDoorOpen(world, x, y, z));
    }
}
