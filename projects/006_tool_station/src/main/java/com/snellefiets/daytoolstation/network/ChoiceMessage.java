package com.snellefiets.daytoolstation.network;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daytoolstation.repair.Choices;
import com.snellefiets.daytoolstation.repair.RepairMode;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** To the server: this is the button I chose in the station that I have open. */
public class ChoiceMessage implements IMessage {

    private int number;

    /** Forge needs this constructor when receiving. */
    public ChoiceMessage() {}

    public ChoiceMessage(RepairMode choice) {
        number = choice.ordinal();
    }

    @Override
    public void toBytes(ByteBuf data) {
        data.writeByte(number);
    }

    @Override
    public void fromBytes(ByteBuf data) {
        number = data.readByte();
    }

    /** null = the client sent a number that does not exist. */
    @Nullable
    RepairMode choice() {
        return RepairMode.of(number);
    }

    public static class Handler implements IMessageHandler<ChoiceMessage, IMessage> {

        /** In 1.7.10 Forge calls this in the normal server tick. */
        @Override
        public IMessage onMessage(ChoiceMessage message, MessageContext context) {
            RepairMode choice = message.choice();
            if (choice != null) Choices.report(context.getServerHandler().playerEntity, choice);
            return null;
        }
    }
}
