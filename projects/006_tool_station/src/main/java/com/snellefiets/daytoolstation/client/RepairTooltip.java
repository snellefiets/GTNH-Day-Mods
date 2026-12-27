package com.snellefiets.daytoolstation.client;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daytoolstation.repair.Preview;
import com.snellefiets.daytoolstation.repair.RepairMode;
import com.snellefiets.daytoolstation.repair.StationContent;
import com.snellefiets.daytoolstation.repair.Supply;

import tconstruct.tools.inventory.ToolStationContainer;

/** The text on a button: what it does and what would come out right now. */
final class RepairTooltip {

    private static final String LANG_PREFIX = "daytoolstation.button.";

    /** Last calculated for this button in this tick. */
    @Nullable
    private RepairMode calculatedFor;
    private long tick;
    @Nullable
    private Preview preview;
    private MaterialWord word = MaterialWord.INGOT;

    void addLines(GuiContainer gui, RepairMode button, List<String> lines) {
        calculate(gui, button);
        String name = LANG_PREFIX + button.key();
        lines.add(StatCollector.translateToLocal(name));
        if (preview != null) lines.add(result(preview));
        lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(name + ".info" + word.suffix));
    }

    private String result(Preview preview) {
        if (preview.ingots == 0) {
            return EnumChatFormatting.YELLOW
                + StatCollector.translateToLocal(LANG_PREFIX + "not_worth_it" + word.suffix);
        }
        String ingots = preview.ingots == 1 ? StatCollector.translateToLocal(LANG_PREFIX + "one_ingot" + word.suffix)
            : StatCollector.translateToLocalFormatted(LANG_PREFIX + "ingots" + word.suffix, preview.ingots);
        String after = preview.supply == Supply.AMMO ? "then_ammo" : "then_percent";
        return EnumChatFormatting.GREEN
            + StatCollector.translateToLocalFormatted(LANG_PREFIX + after, ingots, preview.levelAfter);
    }

    /** At most once per tick, drawing happens much more often. */
    private void calculate(GuiContainer gui, RepairMode button) {
        long now = Minecraft.getMinecraft().theWorld.getTotalWorldTime();
        if (button == calculatedFor && now == tick) return;
        calculatedFor = button;
        tick = now;
        preview = null;
        word = MaterialWord.INGOT;
        if (!(gui.inventorySlots instanceof ToolStationContainer station)) return;
        ItemStack tool = StationContent.tool(station);
        if (tool == null) return;
        ItemStack[] material = StationContent.material(station);
        preview = Preview.of(button, material, tool);
        if (preview != null) word = MaterialWord.of(oreNames(material));
    }

    private static List<List<String>> oreNames(ItemStack[] material) {
        return Arrays.stream(material)
            .filter(Objects::nonNull)
            .map(RepairTooltip::oreNames)
            .collect(Collectors.toList());
    }

    private static List<String> oreNames(ItemStack stack) {
        return Arrays.stream(OreDictionary.getOreIDs(stack))
            .mapToObj(OreDictionary::getOreName)
            .collect(Collectors.toList());
    }
}
