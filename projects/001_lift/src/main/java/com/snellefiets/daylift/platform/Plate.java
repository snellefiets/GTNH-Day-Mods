package com.snellefiets.daylift.platform;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

/** The only solid part of a platform, and who is standing on it. */
public final class Plate {

    static final double THICKNESS = 2.0 / 16.0;
    /** Whoever has their feet this close to the upper edge stands on it. */
    static final double SAME_HEIGHT = 0.05;

    private final EntityPlatform platform;

    Plate(EntityPlatform platform) {
        this.platform = platform;
    }

    double upperEdge() {
        return platform.posY + THICKNESS;
    }

    AxisAlignedBB box() {
        AxisAlignedBB cart = platform.boundingBox;
        return AxisAlignedBB
            .getBoundingBox(cart.minX, cart.minY, cart.minZ, cart.maxX, cart.minY + THICKNESS, cart.maxZ);
    }

    /** Does it stand on the plate? Whoever stands beside it on the floor and only reaches over does not count. */
    public boolean carries(Entity entity) {
        AxisAlignedBB box = entity.boundingBox;
        AxisAlignedBB cart = platform.boundingBox;
        return Math.abs(box.minY - upperEdge()) <= SAME_HEIGHT && box.maxX > cart.minX
            && box.minX < cart.maxX
            && box.maxZ > cart.minZ
            && box.minZ < cart.maxZ;
    }

    /** Is it higher than somebody who stands on the plate? */
    boolean isBelow(Entity entity) {
        return entity.boundingBox.minY > upperEdge() + SAME_HEIGHT;
    }

    boolean isOccupied() {
        return !players().isEmpty();
    }

    /** Is somebody standing on it besides the rider? */
    boolean hasSecondPlayer() {
        return players().stream()
            .anyMatch(player -> player != platform.riddenByEntity);
    }

    /** The rider too. */
    private List<EntityPlayer> players() {
        List<EntityPlayer> players = platform.worldObj.getEntitiesWithinAABB(EntityPlayer.class, platform.boundingBox);
        players.removeIf(player -> !player.isEntityAlive() || !carries(player));
        return players;
    }
}
