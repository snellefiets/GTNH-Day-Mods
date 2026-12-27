package com.snellefiets.daytoolstation;

import net.minecraft.item.ItemStack;

import com.snellefiets.daytoolstation.network.Network;
import com.snellefiets.daytoolstation.repair.Choices;
import com.snellefiets.daytoolstation.repair.RepairMode;
import com.snellefiets.daytoolstation.repair.RepairRules;

import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;

/** Runs on client and server. */
public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        DayToolStation.LOG.info("{} {}", DayToolStation.MOD_NAME, Tags.VERSION);
        Network.register();
    }

    /** Only now is it settled which repair rules the other mods use. */
    public void loadComplete(FMLLoadCompleteEvent event) {
        RepairRules.install();
    }

    /** Nothing from this world may get into the next one. */
    public void serverStopped(FMLServerStoppedEvent event) {
        Choices.clear();
    }

    /** What the player at this screen has chosen. Only the client knows that. */
    public RepairMode ownChoice(ItemStack tool) {
        return RepairMode.SINGLE;
    }
}
