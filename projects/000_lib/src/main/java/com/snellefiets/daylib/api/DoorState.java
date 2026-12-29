package com.snellefiets.daylib.api;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.world.World;

import com.snellefiets.daylib.door.SpecialDoors;

/** Is there a door, a trapdoor or a gate, and is it closed? Also knows those of Carpenter's Blocks and Thaumcraft. */
public enum DoorState {

    /** Not a door at all. */
    NONE,
    OPEN,
    CLOSED;

    /** @param block the block at this position */
    public static DoorState at(World world, int x, int y, int z, Block block) {
        SpecialDoors.Door special = SpecialDoors.of(block);
        if (special != null) return of(special.isClosed(world, x, y, z));
        // This one works for both halves of a door
        if (block instanceof BlockDoor door) return of(!door.func_150015_f(world, x, y, z));
        if (block instanceof BlockTrapDoor) {
            return of(!BlockTrapDoor.func_150118_d(world.getBlockMetadata(x, y, z)));
        }
        if (block instanceof BlockFenceGate) {
            return of(!BlockFenceGate.isFenceGateOpen(world.getBlockMetadata(x, y, z)));
        }
        return NONE;
    }

    private static DoorState of(boolean closed) {
        return closed ? CLOSED : OPEN;
    }
}
