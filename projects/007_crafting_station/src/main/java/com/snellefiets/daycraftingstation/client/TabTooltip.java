package com.snellefiets.daycraftingstation.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.snellefiets.daycraftingstation.station.StationContainer;
import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.Tab;

/** What stands next to the mouse on a tab. */
final class TabTooltip {

    private TabTooltip() {}

    static List<String> forAll(int chests) {
        List<String> lines = new ArrayList<>();
        lines.add(StatCollector.translateToLocalFormatted(CombinedStorage.NAME, chests));
        lines.add(EnumChatFormatting.GRAY + translate("tab.all.tip"));
        return lines;
    }

    static List<String> forChest(StationContainer station, Tab tab) {
        List<String> lines = new ArrayList<>();
        lines.add(NamedLine.asText(tab.name, tab.marks.icons()));
        lines.add(EnumChatFormatting.GRAY + tab.location);
        lines.add(EnumChatFormatting.GRAY + fillLevel(station, tab.number));
        if (tab.number == station.mainChest()) {
            lines.add(EnumChatFormatting.GOLD + translate("main"));
            lines.add(EnumChatFormatting.GRAY + translate("main.tip"));
            lines.add(EnumChatFormatting.DARK_GRAY + translate("main.unset"));
        } else {
            lines.add(EnumChatFormatting.DARK_GRAY + translate("main.set"));
        }
        return lines;
    }

    private static String translate(String key) {
        return StatCollector.translateToLocal("daycraftingstation." + key);
    }

    /** For a drawer or barrel the number of slots says nothing, and they all look the same. */
    private static String fillLevel(StationContainer station, int number) {
        List<String> contents = new ArrayList<>();
        for (Slot slot : station.slots(number)) {
            if (!slot.getHasStack()) continue;
            String name = slot.getStack()
                .getDisplayName();
            contents.add(name);
        }
        if (station.isBulk(number) && !contents.isEmpty()) return String.join(", ", contents);
        int slots = station.slots(number)
            .size();
        return StatCollector.translateToLocalFormatted("daycraftingstation.tab.used", contents.size(), slots);
    }
}
