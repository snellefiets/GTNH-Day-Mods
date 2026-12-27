package com.snellefiets.daylift.ride;

import java.util.function.Predicate;

import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.RailMeta;

/** Which key leads where, depending on where the platform hangs and where the rider is looking. Without a world. */
final class KeyRules {

    private static final double QUARTER = 90.0;
    private static final double HALF = 0.5;

    private KeyRules() {}

    /** The view of a player, rounded to one of the four compass directions. */
    static ForgeDirection facing(float yaw) {
        return RailMeta.front(MathHelper.floor_double(yaw / QUARTER + HALF));
    }

    /**
     * @param goesOn does a rail lead from here in this direction?
     * @return null if the key does nothing here
     */
    static ForgeDirection direction(Key key, float yaw, ForgeDirection face, Predicate<ForgeDirection> goesOn) {
        ForgeDirection facing = facing(yaw);
        ForgeDirection direction = face == ForgeDirection.UP ? byFacing(key, facing)
            : onWall(key, facing, face, goesOn.test(ForgeDirection.UP) || goesOn.test(ForgeDirection.DOWN));
        return direction != null && goesOn.test(direction) ? direction : null;
    }

    private static ForgeDirection byFacing(Key key, ForgeDirection facing) {
        return switch (key) {
            case W -> facing;
            case S -> facing.getOpposite();
            case D -> facing.getRotation(ForgeDirection.UP);
            case A -> facing.getRotation(ForgeDirection.UP)
                .getOpposite();
        };
    }

    /** @param upOrDown does it go up or down here? Then W and S only do that, no matter where the rider is looking */
    private static ForgeDirection onWall(Key key, ForgeDirection facing, ForgeDirection face, boolean upOrDown) {
        boolean alongWall = facing != face && facing != face.getOpposite();
        if (!key.isForwardOrBack()) {
            // For someone who looks along the wall, A and D work as if they were looking at the wall
            return byFacing(key, alongWall ? face.getOpposite() : facing);
        }
        if (upOrDown) return key == Key.W ? ForgeDirection.UP : ForgeDirection.DOWN;
        return alongWall ? byFacing(key, facing) : null;
    }
}
