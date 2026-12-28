package com.snellefiets.daylib.glass.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;

import com.snellefiets.daylib.glass.Inspectors;
import com.snellefiets.daylib.glass.ItemInspectionGlass;

/** What the player is looking at through the glass. */
final class GlassTarget {

    private GlassTarget() {}

    /** @return {@code null} without the glass in the hand, or if no mod knows this block */
    static ChunkCoordinates find(Minecraft mc) {
        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return null;
        if (mc.thePlayer == null || !ItemInspectionGlass.isHeldBy(mc.thePlayer)) return null;
        boolean isKnown = Inspectors.registered()
            .knows(mc.theWorld, hit.blockX, hit.blockY, hit.blockZ);
        return isKnown ? new ChunkCoordinates(hit.blockX, hit.blockY, hit.blockZ) : null;
    }
}
