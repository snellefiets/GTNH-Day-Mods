package com.snellefiets.daywaterflows.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.blockstate.properties.DirectionBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelRegistry;
import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.DayWaterFlowsBlocks;

/** Tells GTNHLib where intake and outlet point. The files in blockstates assign the models to that. */
public final class PipeEndModel {

    private static final int SIDE_IN_META = 7;

    private PipeEndModel() {}

    /** In preInit, afterwards GTNHLib looks for models. The blocks must be registered already. */
    public static void register() {
        ModelRegistry.registerModid(DayWaterFlows.MOD_ID);
        opening(DayWaterFlowsBlocks.intake);
        opening(DayWaterFlowsBlocks.outlet);
    }

    /** A picture from textures/blocks. It is loaded together with the models. */
    public static IIcon sprite(String name) {
        return Minecraft.getMinecraft()
            .getTextureMapBlocks()
            .getAtlasSprite(DayWaterFlows.MOD_ID + ":blocks/" + name);
    }

    private static void opening(Block pipeEnd) {
        // In the inventory you see top, south and east, so the opening points south there
        BlockPropertyRegistry.registerBlockItemProperty(
            pipeEnd,
            DirectionBlockProperty.facing(SIDE_IN_META, ForgeDirection::ordinal, ForgeDirection::getOrientation),
            ForgeDirection.SOUTH);
    }
}
