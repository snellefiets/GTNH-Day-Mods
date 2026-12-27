package com.snellefiets.daylightball;

/**
 * Client only: makes a ball glow under water. Angelica turns off every light there, and it asks for them while an
 * entity
 * ticks. During such a tick the ball says that it is not in water and reports a weaker light.
 */
final class UnderwaterGlow {

    /** Only the client thread changes this. */
    private static boolean active;

    private UnderwaterGlow() {}

    static void during(Runnable tick) {
        active = true;
        try {
            tick.run();
        } finally {
            active = false;
        }
    }

    static boolean isActive() {
        return active;
    }
}
