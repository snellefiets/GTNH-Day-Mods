package com.snellefiets.daylightball;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;

/**
 * Runs on the client only. Classes from net.minecraft.client may only be used from here, they do not exist on a server.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        if (Loader.isModLoaded("angelica")) {
            FMLCommonHandler.instance()
                .bus()
                .register(new DiverLights());
        }
    }
}
