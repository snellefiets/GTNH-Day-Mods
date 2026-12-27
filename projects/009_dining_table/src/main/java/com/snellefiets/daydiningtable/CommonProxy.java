package com.snellefiets.daydiningtable;

import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.daydiningtable.network.MealStatus;
import com.snellefiets.daydiningtable.network.Network;
import com.snellefiets.daydiningtable.table.TileDiningTable;
import com.snellefiets.daydiningtable.window.WindowHandler;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

/** Runs on client and server. */
public class CommonProxy {

    /** Block, tile entity and network channel. */
    public void preInit(FMLPreInitializationEvent event) {
        DayDiningTable.LOG.info("{} {}", DayDiningTable.MOD_NAME, Tags.VERSION);
        DayDiningTableBlocks.register();
        Network.register();
    }

    /** Window. */
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(DayDiningTable.instance, new WindowHandler());
    }

    /** Recipes. From here on the items and materials of the other mods are known. */
    public void postInit(FMLPostInitializationEvent event) {
        DayDiningTableRecipes.register();
    }

    /** Only the player's side has a window. */
    public Object createWindow(EntityPlayer player, TileDiningTable table) {
        return null;
    }

    /** This message only arrives on the player's side. */
    public void receive(MealStatus status) {}
}
