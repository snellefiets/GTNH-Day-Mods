package com.snellefiets.dayoutfitchest;

import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.dayoutfitchest.chest.TileOutfitChest;
import com.snellefiets.dayoutfitchest.outfit.Places;
import com.snellefiets.dayoutfitchest.window.WindowHandler;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

/** Runs on client and server. */
public class CommonProxy {

    /** Block and tile entity. */
    public void preInit(FMLPreInitializationEvent event) {
        DayOutfitChest.LOG.info("{} {}", DayOutfitChest.MOD_NAME, Tags.VERSION);
        DayOutfitChestBlocks.register();
    }

    /** Window. */
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(DayOutfitChest.instance, new WindowHandler());
    }

    /** Recipe and slots of the other mods. From here on all of them are ready. */
    public void postInit(FMLPostInitializationEvent event) {
        DayOutfitChestRecipes.register();
        Places.register();
    }

    /** Only the player's side has a window. */
    public Object window(EntityPlayer player, TileOutfitChest chest) {
        return null;
    }
}
