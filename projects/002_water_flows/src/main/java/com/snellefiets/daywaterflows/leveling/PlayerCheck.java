package com.snellefiets.daywaterflows.leveling;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;

import com.snellefiets.daywaterflows.config.ControlTickerConfig;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.flow.Sides;

/** Whoever moves in or at the water triggers what got stuck there. */
public final class PlayerCheck {

    private final LiquidFlow flow;
    /** Forgets a player by itself as soon as they are gone. */
    private final Map<EntityPlayer, Watched> watched = new WeakHashMap<>();

    public PlayerCheck(LiquidFlow flow) {
        this.flow = flow;
    }

    public void tick() {
        int radius = ControlTickerConfig.playerRadius;
        if (radius == 0) {
            return;
        }
        for (Object one : flow.world.playerEntities) {
            EntityPlayer player = (EntityPlayer) one;
            AreaWalk area = watched.computeIfAbsent(player, added -> new Watched())
                .follow(position(player), radius);
            area.goOn(flow.clock::isUp, flow.waker::wakeForgotten);
        }
    }

    private static ChunkCoordinates position(EntityPlayer player) {
        return new ChunkCoordinates(
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(player.boundingBox.minY),
            MathHelper.floor_double(player.posZ));
    }

    /** Below the player, in one of the two blocks the player takes up, or beside them. */
    private boolean isAtWater(ChunkCoordinates here) {
        if (isLiquid(here.posX, here.posY - 1, here.posZ)) {
            return true;
        }
        return isInOrBesideLiquid(here.posX, here.posY, here.posZ)
            || isInOrBesideLiquid(here.posX, here.posY + 1, here.posZ);
    }

    private boolean isInOrBesideLiquid(int x, int y, int z) {
        if (isLiquid(x, y, z)) {
            return true;
        }
        for (int side = 0; side < Sides.COUNT; side++) {
            if (isLiquid(x + Sides.DX[side], y, z + Sides.DZ[side])) {
                return true;
            }
        }
        return false;
    }

    /** What stands still does not count. */
    private boolean isLiquid(int x, int y, int z) {
        FlowingLiquid liquid = flow.liquidAt(x, y, z);
        return liquid != null && flow.switches.isRunning(liquid);
    }

    private final class Watched {

        /** In this block the player was the last time. */
        private ChunkCoordinates position;
        /** Around it, as far as there was time. */
        private final AreaWalk area = new AreaWalk();

        /** Begins anew as soon as the player is in another block at the water. */
        AreaWalk follow(ChunkCoordinates here, int radius) {
            if (!here.equals(position)) {
                position = here;
                if (isAtWater(here)) {
                    area.begin(here.posX, here.posY, here.posZ, radius);
                }
            }
            return area;
        }
    }
}
