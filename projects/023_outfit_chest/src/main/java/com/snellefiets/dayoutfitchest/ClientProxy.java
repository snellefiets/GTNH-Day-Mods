package com.snellefiets.dayoutfitchest;

import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.dayoutfitchest.chest.TileOutfitChest;
import com.snellefiets.dayoutfitchest.client.ChestModel;
import com.snellefiets.dayoutfitchest.client.GhostIcons;
import com.snellefiets.dayoutfitchest.client.MannequinRenderer;
import com.snellefiets.dayoutfitchest.client.OutfitWindow;
import com.snellefiets.dayoutfitchest.window.OutfitContainer;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Runs on the client only: model and window. Classes from net.minecraft.client may only be used from here, they do not
 * exist on a server.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ChestModel.register();
        GhostIcons.register();
        MannequinRenderer.register();
    }

    @Override
    public Object window(EntityPlayer player, TileOutfitChest chest) {
        return new OutfitWindow(new OutfitContainer(player, chest));
    }
}
