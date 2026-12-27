package com.snellefiets.daylift.track;

import net.minecraft.world.World;

/** Lights the button in a rail. If there is none or it is not loaded, nothing happens. */
public final class ButtonLight {

    private ButtonLight() {}

    public static void turnOn(World world, BlockPos pos) {
        ICallButton button = buttonAt(world, pos);
        if (button != null) button.setLit(true);
    }

    public static void turnOff(World world, BlockPos pos) {
        ICallButton button = buttonAt(world, pos);
        if (button != null) button.setLit(false);
    }

    private static ICallButton buttonAt(World world, BlockPos pos) {
        return world.blockExists(pos.x, pos.y, pos.z)
            && world.getTileEntity(pos.x, pos.y, pos.z) instanceof ICallButton button ? button : null;
    }
}
