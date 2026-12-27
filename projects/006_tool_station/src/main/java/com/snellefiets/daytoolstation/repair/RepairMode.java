package com.snellefiets.daytoolstation.repair;

import org.jetbrains.annotations.Nullable;

/** The three buttons. Their number goes over the network, the order is also the one in the window. */
public enum RepairMode {

    /** One ingot per slot, as Tinkers does it itself. */
    SINGLE("einzeln"),
    /** As many ingots as are fully used. */
    WHOLE_INGOTS("ganze_barren"),
    /** Until nothing is missing. */
    FULL("voll");

    private static final RepairMode[] ALL = values();

    private final String key;

    RepairMode(String key) {
        this.key = key;
    }

    /** Its name in the config and in the language files. */
    public String key() {
        return key;
    }

    /** null = this number does not exist. */
    @Nullable
    public static RepairMode of(int number) {
        return number >= 0 && number < ALL.length ? ALL[number] : null;
    }

    /** null = this key does not exist. */
    @Nullable
    public static RepairMode of(String key) {
        for (RepairMode mode : ALL) {
            if (mode.key()
                .equals(key)) {
                return mode;
            }
        }
        return null;
    }
}
