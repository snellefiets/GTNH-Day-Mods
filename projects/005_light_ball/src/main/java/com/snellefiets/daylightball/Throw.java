package com.snellefiets.daylightball;

/** Where a thrown ball starts and how fast it flies in which direction. Pure math, without Minecraft. */
final class Throw {

    /** Blocks per tick, as with the snowball. */
    static final double SPEED = 1.5;
    /** A snowball also starts this far beside and below the eye. That still fits next to a wall. */
    private static final double SIDE_OFFSET = 0.16;
    private static final double DOWN_OFFSET = 0.1;

    final double startX;
    final double startY;
    final double startZ;
    final double speedX;
    final double speedY;
    final double speedZ;

    /** x, y, z: the player's eye. Yaw 0 is south, 90 is west. Pitch -90 is straight up. */
    Throw(double x, double y, double z, float yaw, float pitch) {
        double yawRadians = Math.toRadians(yaw);
        double pitchRadians = Math.toRadians(pitch);
        startX = x - Math.cos(yawRadians) * SIDE_OFFSET;
        startY = y - DOWN_OFFSET;
        startZ = z - Math.sin(yawRadians) * SIDE_OFFSET;
        speedX = -Math.sin(yawRadians) * Math.cos(pitchRadians) * SPEED;
        speedY = -Math.sin(pitchRadians) * SPEED;
        speedZ = Math.cos(yawRadians) * Math.cos(pitchRadians) * SPEED;
    }
}
