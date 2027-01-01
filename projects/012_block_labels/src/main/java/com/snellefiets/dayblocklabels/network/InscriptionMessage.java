package com.snellefiets.dayblocklabels.network;

import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.dayblocklabels.label.InscriptionChange;
import com.snellefiets.dayblocklabels.window.LabelContainer;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player changes the name, the labels or the tags in the open window. */
public final class InscriptionMessage implements IMessage {

    /** Number of the open window, as assigned by Minecraft. */
    int windowId;
    /** {@code null} if the client sent one that does not exist. */
    InscriptionChange change;
    String text;

    /** Forge needs this one. */
    public InscriptionMessage() {}

    public InscriptionMessage(int windowId, InscriptionChange change, String text) {
        this.windowId = windowId;
        this.change = change;
        this.text = text;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(windowId);
        buffer.writeByte(change.ordinal());
        ByteBufUtils.writeUTF8String(buffer, text);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        windowId = buffer.readInt();
        int number = buffer.readUnsignedByte();
        InscriptionChange[] changes = InscriptionChange.values();
        change = number < changes.length ? changes[number] : null;
        text = ByteBufUtils.readUTF8String(buffer);
    }

    public static final class Handler implements IMessageHandler<InscriptionMessage, IMessage> {

        @Override
        public IMessage onMessage(InscriptionMessage message, MessageContext context) {
            EntityPlayer player = context.getServerHandler().playerEntity;
            if (message.change != null && player.openContainer instanceof LabelContainer container
                && container.windowId == message.windowId) {
                container.changeInscription(player, message.change, message.text);
            }
            return null;
        }
    }
}
