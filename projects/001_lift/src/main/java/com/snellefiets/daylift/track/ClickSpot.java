package com.snellefiets.daylift.track;

import net.minecraftforge.common.util.ForgeDirection;

/** Where a block was clicked: on which side and how far away from its center. */
public final class ClickSpot {

    private static final double CENTER = 0.5;

    public final ForgeDirection side;
    private final double x;
    private final double y;
    private final double z;

    /** @param hitX to hitZ the way Minecraft gives them, 0 to 1 */
    public ClickSpot(ForgeDirection side, double hitX, double hitY, double hitZ) {
        this.side = side;
        x = hitX - CENTER;
        y = hitY - CENTER;
        z = hitZ - CENTER;
    }

    /** From the center it is this far in this direction, at most half a block. */
    double towards(ForgeDirection direction) {
        return x * direction.offsetX + y * direction.offsetY + z * direction.offsetZ;
    }
}
