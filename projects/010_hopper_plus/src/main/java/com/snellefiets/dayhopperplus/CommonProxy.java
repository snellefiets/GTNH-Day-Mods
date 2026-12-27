package com.snellefiets.dayhopperplus;

import net.minecraft.entity.player.EntityPlayer;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.snellefiets.dayhopperplus.hopper.TileHopperPlus;
import com.snellefiets.dayhopperplus.window.WindowHandler;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

/** What the mod does in each loading phase. On the client, {@link ClientProxy} adds picture and window. */
public class CommonProxy {

    /** Reads the config, then registers block, item and tile entity. */
    public void preInit(FMLPreInitializationEvent event) {
        DayHopperPlus.LOG.info("{} {}", DayHopperPlus.MOD_NAME, Tags.VERSION);
        try {
            DayHopperPlusConfig.register();
        } catch (ConfigException error) {
            throw new IllegalStateException("config/dayhopperplus.cfg", error);
        }
        DayHopperPlusBlocks.register();
    }

    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(DayHopperPlus.instance, new WindowHandler());
    }

    /** Recipes. From here on the items and materials of the other mods are known. */
    public void postInit(FMLPostInitializationEvent event) {
        DayHopperPlusRecipes.register();
    }

    /** Only for what has to run after all other mods. */
    public void loadComplete(FMLLoadCompleteEvent event) {
        DayHopperPlusRecipes.registerReverse();
    }

    /** Only the player's side has a window. */
    public Object window(EntityPlayer player, TileHopperPlus hopper, int slots) {
        return null;
    }
}
