package com.snellefiets.daycraftingstation;

import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Container;
import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.daycraftingstation.client.ClientStationGuiHandler;
import com.snellefiets.daycraftingstation.client.HeadingIcons;
import com.snellefiets.daycraftingstation.client.NewlyFilledSlots;
import com.snellefiets.daycraftingstation.client.StationOverlayHandler;
import com.snellefiets.daycraftingstation.client.TabBar;
import com.snellefiets.daycraftingstation.client.questbook.QuestButton;
import com.snellefiets.daycraftingstation.client.recipe.NeedsList;
import com.snellefiets.daycraftingstation.client.recipe.SumInNei;
import com.snellefiets.daycraftingstation.client.stock.StationBehind;
import com.snellefiets.daycraftingstation.client.stock.SumInTooltip;
import com.snellefiets.daycraftingstation.network.BulkContents;
import com.snellefiets.daycraftingstation.network.StationOpened;
import com.snellefiets.daycraftingstation.station.StationContainer;
import com.snellefiets.daycraftingstation.station.StationGuiHandler;
import com.snellefiets.daycraftingstation.storage.StorageMirror;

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
        MinecraftForge.EVENT_BUS.register(new SumInTooltip());
        MinecraftForge.EVENT_BUS.register(new StationBehind());
        // These classes know NEI, without NEI nobody may load them
        if (Loader.isModLoaded("NotEnoughItems")) {
            TabBar.register();
            HeadingIcons.register();
            StationOverlayHandler.register();
            SumInNei.register();
            NeedsList.register();
            // These also know BetterQuesting
            if (Loader.isModLoaded("betterquesting")) QuestButton.register();
        }
    }

    @Override
    public void receive(StationOpened message) {
        guiHandler.receive(message);
    }

    @Override
    public void receive(BulkContents message) {
        Container open = Minecraft.getMinecraft().thePlayer.openContainer;
        if (open instanceof StationContainer station && station.storage instanceof StorageMirror storage) {
            storage.setBulkContents(message.piles);
        }
    }
}
