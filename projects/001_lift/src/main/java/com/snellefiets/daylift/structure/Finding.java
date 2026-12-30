package com.snellefiets.daylift.structure;

import java.util.Locale;

/** Everything that can be shown at the button or in the chat. */
public enum Finding {

    READY,
    NO_PLATFORM,
    TOO_MANY_PLATFORMS,
    NO_POWER_UNIT,
    POWER_UNIT_OFF,
    /** With position: x, y, z. */
    VENT_BLOCKED,
    /** With count: present, needed. */
    TOO_SHORT,
    /** With count: present, allowed. */
    TOO_LONG,
    /** With position: x, y, z. Only this spot is blocked, the lift drives everywhere else. */
    LANE_BLOCKED,
    NO_BUTTON,
    OCCUPIED,
    /** Empty on its way to a button. */
    MOVING,
    /** With amount in L: present, needed. */
    NOT_ENOUGH_STEAM,
    /** With count: present, allowed. Always shown at the button. */
    LENGTH,
    NO_WAY,
    TOO_FAR_AWAY,
    /** Only told to a rider who asks for a stop. */
    NOT_ON_PLATFORM;

    /** Does this keep the lift from driving? */
    boolean preventsRide() {
        return this != READY && this != LENGTH && this != LANE_BLOCKED;
    }

    /** The text for it in the language files. */
    public String langKey() {
        return "daylift.structure." + name().toLowerCase(Locale.ROOT);
    }
}
