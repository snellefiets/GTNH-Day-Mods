package com.snellefiets.daycreatures.goose;

import com.snellefiets.daycreatures.DayCreatures;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Tells a client that wild geese pass by. */
public final class FlockMessage implements IMessage {

    private FlockRoute route;

    /** For Forge, which fills it afterwards. */
    public FlockMessage() {}

    FlockMessage(FlockRoute route) {
        this.route = route;
    }

    FlockRoute route() {
        return route;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeDouble(route.x);
        buffer.writeDouble(route.z);
        buffer.writeDouble(route.direction);
        buffer.writeDouble(route.height);
        buffer.writeInt(route.seed);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        double[] start = { buffer.readDouble(), buffer.readDouble() };
        route = new FlockRoute(start, buffer.readDouble(), buffer.readDouble(), buffer.readInt());
    }

    /** Runs on the client. */
    public static final class Handler implements IMessageHandler<FlockMessage, IMessage> {

        @Override
        public IMessage onMessage(FlockMessage message, MessageContext context) {
            DayCreatures.proxy.showFlock(message.route);
            return null;
        }
    }
}
