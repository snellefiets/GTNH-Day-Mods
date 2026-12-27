package com.snellefiets.daylib.tickbreak.network;

import com.snellefiets.daylib.DayLib;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** How many ticks are left. In between the client counts on its own. */
public final class CountdownMessage implements IMessage {

    private int ticksLeft;

    /** Forge needs this one. */
    public CountdownMessage() {}

    public CountdownMessage(int ticksLeft) {
        this.ticksLeft = ticksLeft;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(ticksLeft);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        ticksLeft = buf.readInt();
    }

    public static final class Handler implements IMessageHandler<CountdownMessage, IMessage> {

        @Override
        public IMessage onMessage(CountdownMessage message, MessageContext context) {
            DayLib.proxy.receiveCountdown(message.ticksLeft);
            return null;
        }
    }
}
