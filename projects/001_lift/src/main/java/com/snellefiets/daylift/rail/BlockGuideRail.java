package com.snellefiets.daylift.rail;

import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.RailMeta;
import com.snellefiets.daylift.track.TrackPartType;
import com.snellefiets.daylift.track.WrenchRotation;

/** The rail. It runs vertically, horizontally or in the floor, depending on the metadata. */
public class BlockGuideRail extends BlockTrackPart {

    private final String horizontal;

    /**
     * @param front      picture of the front from textures/blocks if it runs vertically
     * @param horizontal the same for horizontal
     */
    public BlockGuideRail(String name, String front, String horizontal) {
        super(TrackPartType.RAIL, name, front);
        this.horizontal = horizontal;
    }

    @Override
    String front(int meta) {
        return RailMeta.isVertical(meta) ? super.front(meta) : horizontal;
    }

    @Override
    public boolean isTurnable() {
        return true;
    }

    @Override
    int turned(int meta, ForgeDirection side, ForgeDirection field) {
        return WrenchRotation.turnedRail(meta, side, field);
    }
}
