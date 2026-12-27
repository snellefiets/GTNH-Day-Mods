package com.snellefiets.daylift.ride;

import io.netty.buffer.ByteBuf;

/** What the client has to know about a ride besides its route. */
public final class RideStatus {

    private static final int NO_KEY = -1;

    /** Where it is on the route and where it is going. */
    public static final class Motion {

        public final double position;
        public final double target;
        /** The ride began here. */
        public final double start;
        /** Step per tick, 0 as long as it waits. */
        public final float speed;

        public Motion(double position, double target, double start, float speed) {
            this.position = position;
            this.target = target;
            this.start = start;
            this.speed = speed;
        }
    }

    public final Motion motion;
    /** This many reports of the rider are known to the server. */
    public final byte reports;
    /** The key that it follows, or null. */
    public final Key leading;

    public RideStatus(Motion motion, byte reports, Key leading) {
        this.motion = motion;
        this.reports = reports;
        this.leading = leading;
    }

    /** Has nothing changed except its position? The client already knows that one by itself. */
    public boolean isSameExceptPosition(RideStatus other) {
        return other != null && motion.target == other.motion.target
            && motion.start == other.motion.start
            && motion.speed == other.motion.speed
            && reports == other.reports
            && leading == other.leading;
    }

    public void write(ByteBuf data) {
        data.writeDouble(motion.position);
        data.writeDouble(motion.target);
        data.writeDouble(motion.start);
        data.writeFloat(motion.speed);
        data.writeByte(reports);
        data.writeByte(leading == null ? NO_KEY : leading.ordinal());
    }

    public static RideStatus read(ByteBuf data) {
        Motion motion = new Motion(data.readDouble(), data.readDouble(), data.readDouble(), data.readFloat());
        byte reports = data.readByte();
        int key = data.readByte();
        return new RideStatus(motion, reports, key == NO_KEY ? null : Key.values()[key]);
    }
}
