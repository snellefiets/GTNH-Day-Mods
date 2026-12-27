package com.snellefiets.daylift.ride;

import io.netty.buffer.ByteBuf;

/** What the client of the rider tells the server. */
public final class RiderInput {

    public final PressedKeys keys;
    /** Where the rider is looking. */
    public final float yaw;
    /** Does their view turn along at wall corners? */
    public final boolean turnsAlong;
    /** The place on the route where they see the platform right now. */
    public final double seen;

    public RiderInput(PressedKeys keys, float yaw, boolean turnsAlong, double seen) {
        this.keys = keys;
        this.yaw = yaw;
        this.turnsAlong = turnsAlong;
        this.seen = seen;
    }

    public void write(ByteBuf data) {
        data.writeByte(keys.forward);
        data.writeByte(keys.side);
        data.writeBoolean(keys.shift);
        data.writeFloat(yaw);
        data.writeBoolean(turnsAlong);
        data.writeDouble(seen);
    }

    public static RiderInput read(ByteBuf data) {
        PressedKeys keys = new PressedKeys(data.readByte(), data.readByte(), data.readBoolean());
        return new RiderInput(keys, data.readFloat(), data.readBoolean(), data.readDouble());
    }
}
