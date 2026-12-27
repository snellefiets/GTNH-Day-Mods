package com.snellefiets.daylightball;

/** How fast the ball moves up or down in a liquid, in blocks per tick. Pure math, without Minecraft. */
final class Sinking {

    /** Et Futurum lets items float up that sink more slowly than this. */
    static final double SINK_SPEED = -0.15;
    /** Items float up at this speed. Whoever throws the ball upwards faster really throws it. */
    static final double BUOYANCY = 0.05;

    private Sinking() {}

    static double speedInLiquid(double speedY) {
        return speedY > BUOYANCY ? speedY : Math.min(speedY, SINK_SPEED);
    }
}
