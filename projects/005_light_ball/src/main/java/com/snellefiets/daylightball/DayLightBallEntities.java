package com.snellefiets.daylightball;

import cpw.mods.fml.common.registry.EntityRegistry;

/** The ball in the world. Name and number are final once a world has been played. */
final class DayLightBallEntities {

    /** Tells the entities of this mod apart. Final like the name. */
    private static final int ENTITY_NUMBER = 0;
    /** Horizontal in blocks, the height does not count. As far as for every dropped item. */
    private static final int TRACKING_RANGE = 64;
    /** The client gets the position every so many ticks, as with the snowball. In between it calculates itself. */
    private static final int UPDATE_INTERVAL = 10;

    private DayLightBallEntities() {}

    static void register() {
        EntityRegistry.registerModEntity(
            EntityLightBall.class,
            DayLightBallItems.LIGHT_BALL,
            ENTITY_NUMBER,
            DayLightBall.instance,
            TRACKING_RANGE,
            UPDATE_INTERVAL,
            true);
    }
}
