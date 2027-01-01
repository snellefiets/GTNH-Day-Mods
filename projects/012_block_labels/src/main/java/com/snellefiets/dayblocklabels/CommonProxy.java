package com.snellefiets.dayblocklabels;

import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.dayblocklabels.label.LeftClickHandler;
import com.snellefiets.dayblocklabels.label.MarkedKeeper;
import com.snellefiets.dayblocklabels.label.RightClickHandler;
import com.snellefiets.dayblocklabels.network.Network;
import com.snellefiets.dayblocklabels.window.LabelContainer;
import com.snellefiets.dayblocklabels.window.WindowHandler;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

/** Runs on client and server. */
public class CommonProxy {

    /** Block, item, tile entity and the channel to the server. */
    public void preInit(FMLPreInitializationEvent event) {
        DayBlockLabels.LOG.info("{} {}", DayBlockLabels.MOD_NAME, Tags.VERSION);
        DayBlockLabelsBlocks.register();
        Network.register();
    }

    /** Events and window. */
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new LeftClickHandler());
        MinecraftForge.EVENT_BUS.register(RightClickHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(new MarkedKeeper());
        NetworkRegistry.INSTANCE.registerGuiHandler(DayBlockLabels.instance, new WindowHandler());
    }

    /** Recipes. From here on the items and materials of the other mods are known. */
    public void postInit(FMLPostInitializationEvent event) {
        DayBlockLabelsRecipes.register();
    }

    /** Reports a right click on a block to the server. It only exists on the player's side. */
    public void sendClick(int x, int y, int z, int side, ItemStack stack, float hitX, float hitY, float hitZ) {}

    /** @return what the player at this computer aims at. {@code null} on a server */
    public MovingObjectPosition aimedAt() {
        return null;
    }

    /** The window only exists on the player's side. */
    public Object window(LabelContainer container) {
        return null;
    }
}
