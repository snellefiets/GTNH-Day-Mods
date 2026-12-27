package com.snellefiets.daylift;

import com.snellefiets.daylift.platform.EntityPlatform;

import cpw.mods.fml.common.registry.EntityRegistry;

/** All vehicles of the lift. Name and number are final after the first time playing. */
final class DayLiftEntities {

    private static final String PLATFORM = "plattform";
    private static final int PLATFORM_ID = 0;
    /** Horizontal, in blocks. The height does not count. */
    private static final int TRACKING_RANGE = 80;
    /**
     * Every this many ticks a new position reaches the client, like with the minecart. Target and speed arrive right
     * away.
     */
    private static final int UPDATE_INTERVAL = 3;

    private DayLiftEntities() {}

    static void register() {
        EntityRegistry.registerModEntity(
            EntityPlatform.class,
            PLATFORM,
            PLATFORM_ID,
            DayLift.instance,
            TRACKING_RANGE,
            UPDATE_INTERVAL,
            false);
    }
}
