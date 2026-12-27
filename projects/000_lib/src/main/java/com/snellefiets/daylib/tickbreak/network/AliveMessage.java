package com.snellefiets.daylib.tickbreak.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * A waiting client sends this every second. It says nothing, but without any data the connection would be closed after
 * 30 seconds.
 */
public final class AliveMessage implements IMessage {

    @Override
    public void toBytes(ByteBuf buf) {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    public static final class Handler implements IMessageHandler<AliveMessage, IMessage> {

        @Override
        public IMessage onMessage(AliveMessage message, MessageContext context) {
            return null;
        }
    }
}
