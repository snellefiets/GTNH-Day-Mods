package com.snellefiets.daylift.rail;

import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.TrackPartType;
import com.snellefiets.daylift.track.WrenchRotation;

/** The junction connects rails on all four sides. */
public class BlockJunction extends BlockTrackPart {

    public BlockJunction(String name, String front) {
        super(TrackPartType.JUNCTION, name, front);
    }

    @Override
    public boolean isTurnable() {
        return true;
    }

    @Override
    int turned(int meta, ForgeDirection side, ForgeDirection field) {
        return WrenchRotation.turnedJunction(meta, side, field);
    }
}
