package com.snellefiets.daytoolstation.client;

import java.io.File;
import java.util.Arrays;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import com.snellefiets.daytoolstation.repair.RepairMode;

/** The button chosen last, saved in config/daytoolstation.cfg. */
public final class ChoiceSetting {

    /** Saved in the file of every player, so these names stay forever. */
    private static final String CATEGORY = "knoepfe";
    private static final String ENTRY = "wahl";

    private static final RepairMode DEFAULT = RepairMode.WHOLE_INGOTS;

    private static Configuration file;
    private static Property value;
    private static RepairMode choice = DEFAULT;

    private ChoiceSetting() {}

    public static void read(File location) {
        file = new Configuration(location);
        String[] allowed = Arrays.stream(RepairMode.values())
            .map(RepairMode::key)
            .toArray(String[]::new);
        value = file.get(
            CATEGORY,
            ENTRY,
            DEFAULT.key(),
            "The selected button in Tool Station and Tool Forge. The game writes it here itself on every click.\n"
                + "Allowed: einzeln (Single), ganze_barren (Whole ingots), voll (Full)",
            allowed);
        RepairMode saved = RepairMode.of(value.getString());
        choice = saved == null ? DEFAULT : saved;
        // Always, otherwise an existing file would keep its old comment
        file.save();
    }

    public static RepairMode choice() {
        return choice;
    }

    static void choose(RepairMode newChoice) {
        if (newChoice == choice) return;
        choice = newChoice;
        value.set(newChoice.key());
        file.save();
    }
}
