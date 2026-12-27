package com.snellefiets.daylift;

import com.snellefiets.daylift.rail.BlockEdge;
import com.snellefiets.daylift.rail.BlockGuideRail;
import com.snellefiets.daylift.rail.BlockGuideRailWithButton;
import com.snellefiets.daylift.rail.BlockInnerEdge;
import com.snellefiets.daylift.rail.BlockJunction;
import com.snellefiets.daylift.rail.ItemTrackPart;
import com.snellefiets.daylift.rail.TileGuideRailWithButton;
import com.snellefiets.daylift.track.TrackPartType;

import cpw.mods.fml.common.registry.GameRegistry;

/** All blocks of the lift. The names are part of the save and final after the first time playing. */
public final class DayLiftBlocks {

    public static final String GUIDE_RAIL = "fuehrungsschiene";
    public static final String GUIDE_RAIL_WITH_BUTTON = "schiene_mit_knopf";
    public static final String JUNCTION = "guide_rail_junction";
    /** Called Outer Edge in the game. The old name stays so that placed ones do not vanish from the world. */
    public static final String OUTER_EDGE = "guide_rail_corner";
    public static final String INNER_EDGE = "guide_rail_inner_edge";

    public static BlockGuideRail guideRail;
    public static BlockGuideRailWithButton guideRailWithButton;
    public static BlockJunction junction;
    public static BlockEdge outerEdge;
    public static BlockInnerEdge innerEdge;

    private DayLiftBlocks() {}

    static void register() {
        guideRail = new BlockGuideRail(GUIDE_RAIL, "guide_rail_front", "guide_rail_horizontal");
        GameRegistry.registerBlock(guideRail, ItemTrackPart.class, GUIDE_RAIL);
        guideRailWithButton = new BlockGuideRailWithButton(
            GUIDE_RAIL_WITH_BUTTON,
            "guide_rail_button",
            "guide_rail_horizontal_button");
        GameRegistry.registerBlock(guideRailWithButton, ItemTrackPart.class, GUIDE_RAIL_WITH_BUTTON);
        junction = new BlockJunction(JUNCTION, "junction");
        GameRegistry.registerBlock(junction, ItemTrackPart.class, JUNCTION);
        outerEdge = new BlockEdge(TrackPartType.OUTER_EDGE, OUTER_EDGE, "guide_rail_horizontal", "guide_rail_front");
        GameRegistry.registerBlock(outerEdge, ItemTrackPart.class, OUTER_EDGE);
        innerEdge = new BlockInnerEdge(INNER_EDGE, "inner_edge");
        GameRegistry.registerBlock(innerEdge, ItemTrackPart.class, INNER_EDGE);
        GameRegistry.registerTileEntity(TileGuideRailWithButton.class, DayLift.MOD_ID + ":" + GUIDE_RAIL_WITH_BUTTON);
    }
}
