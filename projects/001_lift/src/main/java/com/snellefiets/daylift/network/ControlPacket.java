package com.snellefiets.daylift.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.snellefiets.daylift.ride.RiderInput;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What the rider is pressing right now. Only goes to the server when something has changed. */
public class ControlPacket implements IMessage {

    private RiderInput input;

    /** Forge needs this constructor when receiving. */
    public ControlPacket() {}

    public ControlPacket(RiderInput input) {
        this.input = input;
    }

    @Override
    public void toBytes(ByteBuf data) {
        input.write(data);
    }

    @Override
    public void fromBytes(ByteBuf data) {
        input = RiderInput.read(data);
    }

    public static class Handler implements IMessageHandler<ControlPacket, IMessage> {

        @Override
        public IMessage onMessage(ControlPacket packet, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (player.ridingEntity instanceof IRidePlatform platform) platform.steer(player, packet.input);
            return null;
        }
    }
}
