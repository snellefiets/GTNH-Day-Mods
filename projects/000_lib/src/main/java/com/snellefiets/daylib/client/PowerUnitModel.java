package com.snellefiets.daylib.client;

import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.blockstate.core.BlockPropertyTrait;
import com.gtnewhorizon.gtnhlib.blockstate.properties.DirectionBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelRegistry;
import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.DayLibBlocks;
import com.snellefiets.daylib.powerunit.TileSteamPowerUnit;

/**
 * Tells GTNHLib which side of the Steam Power Unit has which picture. The pictures are assigned in
 * blockstates/dampfaggregat.json.
 */
public final class PowerUnitModel {

    private PowerUnitModel() {}

    /** In preInit, GTNHLib looks for models after that. The block has to be registered already. */
    public static void register() {
        ModelRegistry.registerModid(DayLib.MOD_ID);
        // The inventory shows top, south and east: vent on top, pressure gauge south
        side("gauge", ForgeDirection.SOUTH, TileSteamPowerUnit::gauge);
        side("vent", ForgeDirection.UP, TileSteamPowerUnit::vent);
    }

    /** A picture from textures/blocks. It is loaded together with the models. */
    public static IIcon sprite(String name) {
        return Minecraft.getMinecraft()
            .getTextureMapBlocks()
            .getAtlasSprite(DayLib.MOD_ID + ":blocks/" + name);
    }

    private static void side(String name, ForgeDirection onItem, Function<TileSteamPowerUnit, ForgeDirection> inWorld) {
        BlockPropertyRegistry.registerBlockItemProperty(DayLibBlocks.steamPowerUnit, new DirectionBlockProperty() {

            @Override
            public String getName() {
                return name;
            }

            @Override
            public boolean hasTrait(BlockPropertyTrait trait) {
                return trait == BlockPropertyTrait.SupportsWorld;
            }

            @Override
            public ForgeDirection getValue(IBlockAccess world, int x, int y, int z) {
                TileEntity tile = world.getTileEntity(x, y, z);
                return tile instanceof TileSteamPowerUnit unit ? inWorld.apply(unit) : onItem;
            }
        }, onItem);
    }
}
