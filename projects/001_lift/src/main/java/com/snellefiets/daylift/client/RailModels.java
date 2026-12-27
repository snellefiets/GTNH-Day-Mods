package com.snellefiets.daylift.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.gtnewhorizon.gtnhlib.blockstate.core.BlockPropertyTrait;
import com.gtnewhorizon.gtnhlib.blockstate.properties.BooleanBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.properties.IntegerBlockProperty;
import com.gtnewhorizon.gtnhlib.blockstate.registry.BlockPropertyRegistry;
import com.gtnewhorizon.gtnhlib.client.model.loading.ModelRegistry;
import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.DayLiftBlocks;
import com.snellefiets.daylift.rail.BlockTrackPart;
import com.snellefiets.daylift.rail.TileGuideRailWithButton;
import com.snellefiets.daylift.track.TrackPartType;

/**
 * Tells GTNHLib where a part points and whether its button is lit. The files in blockstates assign the models, the
 * direction is written there as a number like in the metadata.
 */
public final class RailModels {

    private static final int ALL_BITS = 15;
    /** East and south, these two sides are visible in the inventory. */
    private static final int EDGE_IN_INVENTORY = 3;

    private RailModels() {}

    /** In preInit, after that GTNHLib looks for models. The blocks have to be registered already. */
    public static void register() {
        ModelRegistry.registerModid(DayLift.MOD_ID);
        // The inventory shows top, south and east, so the front is in the south there
        shape(DayLiftBlocks.guideRail, 0);
        shape(DayLiftBlocks.guideRailWithButton, 0);
        shape(DayLiftBlocks.junction, 0);
        shape(DayLiftBlocks.outerEdge, EDGE_IN_INVENTORY);
        shape(DayLiftBlocks.innerEdge, 0);
        BlockPropertyRegistry.registerBlockItemProperty(DayLiftBlocks.guideRailWithButton, new Called(), Boolean.FALSE);
    }

    /** A picture from textures/blocks. It is loaded together with the models. */
    public static IIcon sprite(String name) {
        return Minecraft.getMinecraft()
            .getTextureMapBlocks()
            .getAtlasSprite(DayLift.MOD_ID + ":blocks/" + name);
    }

    private static void shape(BlockTrackPart part, int inInventory) {
        BlockPropertyRegistry.registerBlockItemProperty(part, new Shape(part.type), Integer.valueOf(inInventory));
    }

    /** The metadata. Unassigned values look like the value they count as. */
    private static final class Shape extends IntegerBlockProperty.BitPackedIntegerMetaBlockProperty {

        private final TrackPartType type;

        Shape(TrackPartType type) {
            super("shape", ALL_BITS, 0);
            this.type = type;
        }

        @Override
        public int getValuePrimitive(int meta) {
            return type.validMeta(super.getValuePrimitive(meta));
        }
    }

    /** Is the button lit? The tile entity knows. */
    private static final class Called implements BooleanBlockProperty {

        @Override
        public String getName() {
            return "called";
        }

        @Override
        public boolean hasTrait(BlockPropertyTrait trait) {
            return trait == BlockPropertyTrait.SupportsWorld;
        }

        @Override
        public Boolean getValue(IBlockAccess world, int x, int y, int z) {
            return world.getTileEntity(x, y, z) instanceof TileGuideRailWithButton button && button.isLit();
        }
    }
}
