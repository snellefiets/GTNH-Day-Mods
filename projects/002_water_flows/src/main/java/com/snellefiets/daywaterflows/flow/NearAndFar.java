package com.snellefiets.daywaterflows.flow;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.daywaterflows.config.PerformanceConfig;

/**
 * Which loaded chunks lie near a player. There it flows at the full rate. All others are far and share a fixed quota.
 */
public final class NearAndFar {

    private final LiquidFlow flow;
    private final List<ChunkData> near = new ArrayList<>();
    /** Whoever carries this stamp is near. Every tick there is a new one. */
    private int stamp;

    NearAndFar(LiquidFlow flow) {
        this.flow = flow;
    }

    /** Checks where the players are now. */
    public void update() {
        stamp++;
        near.clear();
        for (Object one : flow.world.playerEntities) {
            EntityPlayer player = (EntityPlayer) one;
            flow.loaded
                .forEachAround(player.chunkCoordX, player.chunkCoordZ, PerformanceConfig.nearRings, this::markNear);
        }
    }

    private void markNear(ChunkData data) {
        if (!isNear(data)) {
            data.stamp = stamp;
            near.add(data);
        }
    }

    public boolean isNear(ChunkData data) {
        return data.stamp == stamp;
    }

    /** The near chunks of all players, each only once. */
    public List<ChunkData> near() {
        return near;
    }

    /** This many near chunks a single player has. */
    public static int perPlayer() {
        int width = 2 * PerformanceConfig.nearRings + 1;
        return width * width;
    }
}
