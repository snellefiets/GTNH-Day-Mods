package com.snellefiets.daytoolstation;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.snellefiets.daytoolstation.client.ButtonBar;
import com.snellefiets.daytoolstation.client.ChoiceSetting;
import com.snellefiets.daytoolstation.client.parts.PartHints;
import com.snellefiets.daytoolstation.repair.Choices;
import com.snellefiets.daytoolstation.repair.RepairMode;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Runs on the client only: setting, buttons and names of parts. Classes from net.minecraft.client may only be used from
 * here, they do
 * not exist on a server.
 */
public class ClientProxy extends CommonProxy {

    private static final boolean HAS_NEI = Loader.isModLoaded("NotEnoughItems");

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ChoiceSetting.read(new File(event.getModConfigurationDirectory(), DayToolStation.MOD_ID + ".cfg"));
    }

    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        super.loadComplete(event);
        if (HAS_NEI) {
            ButtonBar.register();
            PartHints.register();
        } else {
            DayToolStation.LOG.warn(
                "NEI is missing, so there are no buttons and no names of parts, and repairing works as without this mod");
        }
    }

    @Override
    public RepairMode ownChoice(ItemStack tool) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        return HAS_NEI && player != null && Choices.isInOpenStation(player, tool) ? ChoiceSetting.choice()
            : RepairMode.SINGLE;
    }
}
