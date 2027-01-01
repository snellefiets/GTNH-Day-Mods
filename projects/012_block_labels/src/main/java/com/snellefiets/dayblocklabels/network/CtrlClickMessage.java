package com.snellefiets.dayblocklabels.network;

import com.snellefiets.dayblocklabels.label.RightClickHandler;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player right-clicks a line with Ctrl. The held item is not sent, the server knows it. */
public final class CtrlClickMessage implements IMessage {

    int x;
    int y;
    int z;
    int side;

    /** Forge needs this one. */
    public CtrlClickMessage() {}

    public CtrlClickMessage(int x, int y, int z, int side) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.side = side;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(x);
        buffer.writeInt(y);
        buffer.writeInt(z);
        buffer.writeByte(side);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        x = buffer.readInt();
        y = buffer.readInt();
        z = buffer.readInt();
        side = buffer.readByte();
    }

    public static final class Handler implements IMessageHandler<CtrlClickMessage, IMessage> {

        @Override
        public IMessage onMessage(CtrlClickMessage click, MessageContext context) {
            RightClickHandler.INSTANCE
                .clickWithCtrl(context.getServerHandler().playerEntity, click.x, click.y, click.z, click.side);
            return null;
        }
    }
}
