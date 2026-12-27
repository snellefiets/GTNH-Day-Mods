package com.snellefiets.dayhopperplus;

import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.dayhopperplus.client.HopperRenderer;
import com.snellefiets.dayhopperplus.client.HopperWindow;
import com.snellefiets.dayhopperplus.hopper.TileHopperPlus;
import com.snellefiets.dayhopperplus.window.HopperContainer;

import cpw.mods.fml.common.event.FMLInitializationEvent;

/**
 * Runs on the client only: picture and window. Classes from net.minecraft.client may only be used from here, they do
 * not exist on a server.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        HopperRenderer.register();
    }

    @Override
    public Object window(EntityPlayer player, TileHopperPlus hopper, int slots) {
        return new HopperWindow(new HopperContainer(player.inventory, hopper, slots));
    }
}
