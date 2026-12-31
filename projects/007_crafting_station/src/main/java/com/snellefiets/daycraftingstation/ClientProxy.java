package com.snellefiets.daycraftingstation;

import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.daycraftingstation.client.ClientStationGuiHandler;
import com.snellefiets.daycraftingstation.client.HeadingIcons;
import com.snellefiets.daycraftingstation.client.NewlyFilledSlots;
import com.snellefiets.daycraftingstation.client.StationOverlayHandler;
import com.snellefiets.daycraftingstation.client.TabBar;
import com.snellefiets.daycraftingstation.client.questbook.QuestButton;
import com.snellefiets.daycraftingstation.network.StationOpened;
import com.snellefiets.daycraftingstation.station.StationGuiHandler;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import tconstruct.common.TProxyCommon;

/**
 * Runs only on the client: renderers, keys, GUIs. Classes from net.minecraft.client may only be used from here, they do
 * not exist on a server.
 */
public class ClientProxy extends CommonProxy {

    private final ClientStationGuiHandler guiHandler = new ClientStationGuiHandler();

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        TProxyCommon.registerClientGuiHandler(StationGuiHandler.CRAFTING_STATION, guiHandler);
        MinecraftForge.EVENT_BUS.register(new NewlyFilledSlots());
        // These classes know NEI, without NEI nobody may load them
        if (Loader.isModLoaded("NotEnoughItems")) {
            TabBar.register();
            HeadingIcons.register();
            StationOverlayHandler.register();
            // These also know BetterQuesting
            if (Loader.isModLoaded("betterquesting")) QuestButton.register();
        }
    }

    @Override
    public void receive(StationOpened message) {
        guiHandler.receive(message);
    }
}
