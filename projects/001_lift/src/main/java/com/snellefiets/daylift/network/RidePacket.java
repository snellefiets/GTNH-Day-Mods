package com.snellefiets.daylift.network;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerEvent;

import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.ride.RideStatus;
import com.snellefiets.daylift.ride.Route;
import com.snellefiets.daylift.ride.RouteData;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Where a platform is and where it is going, for everyone who sees it. All in one packet, so that an old target never
 * belongs to a new route.
 */
public class RidePacket implements IMessage {

    private int platformId;
    /** Null if the client already knows it. */
    private Route route;
    private RideStatus status;

    /** Forge needs this constructor when receiving. */
    public RidePacket() {}

    public RidePacket(int platformId, Route route, RideStatus status) {
        this.platformId = platformId;
        this.route = route;
        this.status = status;
    }

    @Override
    public void toBytes(ByteBuf data) {
        data.writeInt(platformId);
        status.write(data);
        data.writeBoolean(route != null);
        if (route != null) RouteData.write(route, data);
    }

    @Override
    public void fromBytes(ByteBuf data) {
        platformId = data.readInt();
        status = RideStatus.read(data);
        route = data.readBoolean() ? RouteData.read(data) : null;
    }

    public void sendToAllWatching(Entity platform) {
        ((WorldServer) platform.worldObj).getEntityTracker()
            .func_151247_a(platform, LiftNetwork.CHANNEL.getPacketFrom(this));
    }

    public void sendTo(EntityPlayerMP player) {
        LiftNetwork.CHANNEL.sendTo(this, player);
    }

    public static class Handler implements IMessageHandler<RidePacket, IMessage> {

        @Override
        public IMessage onMessage(RidePacket packet, MessageContext context) {
            Entity entity = DayLift.proxy.clientWorld()
                .getEntityByID(packet.platformId);
            if (entity instanceof IRidePlatform platform) platform.receive(packet.route, packet.status);
            return null;
        }
    }

    /** Whoever gets to see a platform for the first time needs everything once. */
    public static class Watchers {

        @SubscribeEvent
        public void startsTracking(PlayerEvent.StartTracking event) {
            if (!(event.target instanceof IRidePlatform platform)) return;
            if (event.entityPlayer instanceof EntityPlayerMP player) platform.showTo(player);
        }
    }
}
