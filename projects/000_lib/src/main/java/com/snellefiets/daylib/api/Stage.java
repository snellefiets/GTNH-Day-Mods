package com.snellefiets.daylib.api;

/** How far a player has come. The order counts, and the names are saved with the world. */
public enum Stage {

    STONE,
    STEAM,
    LV,
    MV,
    HV,
    EV,
    IV,
    LUV,
    ZPM,
    UV,
    UHV;

    /** GregTech counts its machines from 1 for LV upwards. */
    public static Stage ofTier(int tier) {
        if (tier < 1) return STEAM;
        return values()[Math.min(tier + STEAM.ordinal(), UHV.ordinal())];
    }

    public boolean isAbove(Stage other) {
        return ordinal() > other.ordinal();
    }

    /** @return {@code STONE} for a name nobody knows */
    public static Stage named(String name) {
        for (Stage stage : values()) {
            String known = stage.name();
            if (known.equals(name)) return stage;
        }
        return STONE;
    }
}
