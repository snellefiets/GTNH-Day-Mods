package com.snellefiets.daylib;

import net.minecraft.block.Block;

import com.snellefiets.daylib.powerunit.BlockSteamPowerUnit;
import com.snellefiets.daylib.powerunit.ItemSteamPowerUnit;
import com.snellefiets.daylib.powerunit.TileSteamPowerUnit;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * All blocks of the library. The names are part of the save and are final once a world has been played.
 * <p>
 * The Iron Hull is a mere ingredient, its recipe is registered by the mod that needs it.
 */
public final class DayLibBlocks {

    public static final String STEAM_POWER_UNIT = "dampfaggregat";
    public static final String IRON_HULL = "eisenkasten";

    public static BlockSteamPowerUnit steamPowerUnit;
    public static Block ironHull;

    private DayLibBlocks() {}

    static void register() {
        steamPowerUnit = new BlockSteamPowerUnit();
        GameRegistry.registerBlock(steamPowerUnit, ItemSteamPowerUnit.class, STEAM_POWER_UNIT);
        GameRegistry.registerTileEntity(TileSteamPowerUnit.class, DayLib.MOD_ID + ":" + STEAM_POWER_UNIT);

        ironHull = new BlockIronHull();
        GameRegistry.registerBlock(ironHull, IRON_HULL);
    }
}
