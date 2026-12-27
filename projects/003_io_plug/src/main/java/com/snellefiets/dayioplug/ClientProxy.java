package com.snellefiets.dayioplug;

import cpw.mods.fml.common.event.FMLInitializationEvent;

/**
 * Runs only on the client: renderers, keys, GUIs. Classes from net.minecraft.client may only be used from here, they do
 * not exist on a server.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
    }
}
