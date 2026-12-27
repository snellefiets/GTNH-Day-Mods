package com.snellefiets.daylift.client;

import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

import com.snellefiets.daylift.DayLiftConfig;

/** The building rules on the item, shown with Shift like on the machines of GregTech. */
public final class BuildingRules {

    private static final String KEY = "daylift.rule.";

    private BuildingRules() {}

    /** @param part name of the part. Its rules are in the language files, starting at 1 */
    public static void show(String part, List<String> lines) {
        if (!GuiScreen.isShiftKeyDown()) {
            lines.add(StatCollector.translateToLocal(KEY + "shift"));
            return;
        }
        for (int i = 1; StatCollector.canTranslate(KEY + part + "." + i); i++) {
            lines.add(
                StatCollector.translateToLocalFormatted(
                    KEY + part + "." + i,
                    DayLiftConfig.Column.minRails,
                    DayLiftConfig.Column.maxRails));
        }
    }
}
