package com.snellefiets.daytoolstation.repair;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import com.snellefiets.daytoolstation.DayToolStation;

import cpw.mods.fml.common.FMLCommonHandler;
import tconstruct.tools.inventory.ToolStationContainer;

/**
 * Who has chosen which button? Tinkers asks a rule only with tool and material, without player and without station. So
 * the open station that holds exactly this tool is searched for.
 */
public final class Choices {

    /** Only on the server. The choice reported last is at the end. */
    private static final Map<EntityPlayerMP, RepairMode> REPORTED = new LinkedHashMap<>();

    private Choices() {}

    /** Nothing from this world may get into the next one. */
    public static void clear() {
        REPORTED.clear();
    }

    /** If the tool is in no open station, for example in the Crafting Station, everything stays as before. */
    static RepairMode choiceFor(ItemStack tool) {
        if (FMLCommonHandler.instance()
            .getEffectiveSide()
            .isClient()) {
            return DayToolStation.proxy.ownChoice(tool);
        }
        RepairMode choice = RepairMode.SINGLE;
        for (Map.Entry<EntityPlayerMP, RepairMode> entry : REPORTED.entrySet()) {
            if (isInOpenStation(entry.getKey(), tool)) choice = entry.getValue();
        }
        return choice;
    }

    /** Does the player have the station open that holds this tool? */
    public static boolean isInOpenStation(EntityPlayer player, ItemStack tool) {
        return player.openContainer instanceof ToolStationContainer station && StationContent.tool(station) == tool;
    }

    /** The player has opened a station or pressed a button. */
    public static void report(EntityPlayerMP player, RepairMode choice) {
        REPORTED.keySet()
            .removeIf(other -> other.isDead || !(other.openContainer instanceof ToolStationContainer));
        if (!(player.openContainer instanceof ToolStationContainer station)) return;
        // Remove first, otherwise the player would keep the old place in the order
        REPORTED.remove(player);
        REPORTED.put(player, choice);
        recalculate(station);
    }

    /**
     * Only if a tool is in it: when building a new one, Tinkers would otherwise empty the output slot every second
     * time.
     */
    public static void recalculate(ToolStationContainer station) {
        if (StationContent.tool(station) != null) station.logic.buildTool(station.logic.toolName);
    }
}
