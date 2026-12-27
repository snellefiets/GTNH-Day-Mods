package com.snellefiets.daylift.platform;

import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.RailMeta;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

/**
 * Puts the rider down, always at a certain spot. Otherwise Minecraft would lift them onto some neighboring block when
 * dismounting. Only on the server.
 */
public final class Dismount {

    /** The ground beside it may be at most this much lower than the plate. */
    private static final double STEP_DOWN = 0.7;

    /** Logging out. Comes before Minecraft saves player and world. */
    @SubscribeEvent
    public void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player instanceof EntityPlayerMP player && player.ridingEntity instanceof EntityPlatform platform) {
            platform.ride()
                .stop();
            onThePlate(platform, player);
        }
    }

    /** On a free side, otherwise they stay standing on the plate. */
    static void besideIt(EntityPlatform platform, EntityPlayerMP player) {
        ForgeDirection facing = RailMeta.front(RailMeta.facingPlayer(player))
            .getOpposite();
        ForgeDirection side = side(facing, direction -> canStand(platform, player, direction));
        putDown(platform, player, platform.posX + side.offsetX, platform.posZ + side.offsetZ);
    }

    /**
     * In the direction the rider is looking, otherwise to the right, to the left or behind them.
     *
     * @return UNKNOWN if no side is free
     */
    static ForgeDirection side(ForgeDirection facing, Predicate<ForgeDirection> canStand) {
        ForgeDirection right = facing.getRotation(ForgeDirection.UP);
        for (ForgeDirection side : new ForgeDirection[] { facing, right, right.getOpposite(), facing.getOpposite() }) {
            if (canStand.test(side)) return side;
        }
        return ForgeDirection.UNKNOWN;
    }

    private static boolean canStand(EntityPlatform platform, EntityPlayerMP player, ForgeDirection side) {
        double x = platform.posX + side.offsetX;
        double y = platform.plate()
            .upperEdge();
        double z = platform.posZ + side.offsetZ;
        double half = player.width / 2;
        AxisAlignedBB room = AxisAlignedBB.getBoundingBox(x - half, y, z - half, x + half, y + player.height, z + half);
        return player.worldObj.getCollidingBoundingBoxes(player, room)
            .isEmpty()
            && !player.worldObj.getCollidingBoundingBoxes(player, room.offset(0, -STEP_DOWN, 0))
                .isEmpty();
    }

    /** Exactly where the rider is standing right now. If the platform is gone afterwards, they fall. */
    static void onThePlate(EntityPlatform platform, EntityPlayerMP player) {
        putDown(platform, player, platform.posX, platform.posZ);
    }

    private static void putDown(EntityPlatform platform, EntityPlayerMP player, double x, double z) {
        detach(platform, player);
        double y = platform.plate()
            .upperEdge();
        player.setPositionAndUpdate(x, y, z);
    }

    /** Only cuts the connection, the rider stays where they are. */
    static void detach(EntityPlatform platform, EntityPlayerMP player) {
        platform.riddenByEntity = null;
        player.ridingEntity = null;
        player.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, player, null));
    }
}
