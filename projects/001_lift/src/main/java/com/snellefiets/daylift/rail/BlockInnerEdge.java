package com.snellefiets.daylift.rail;

import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.track.TrackPartType;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Holds the track together on the inside of an angle. Once built it is hidden, so it carries no scaffold, only a line
 * all around.
 */
public class BlockInnerEdge extends BlockEdge {

    /** @param line picture on all four sides from textures/blocks */
    public BlockInnerEdge(String name, String line) {
        super(TrackPartType.INNER_EDGE, name, line, line);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        boolean allAround = ForgeDirection.getOrientation(side).offsetY == 0;
        return allAround ? DayLift.proxy.sprite(front(meta)) : blockIcon;
    }
}
