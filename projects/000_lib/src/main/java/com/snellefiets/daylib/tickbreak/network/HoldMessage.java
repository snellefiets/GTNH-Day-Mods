package com.snellefiets.daylib.tickbreak.network;

import net.minecraft.util.ResourceLocation;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.tickbreak.TickbreakProgress;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Several players: as long as these messages come, everybody waits. The last one is empty. */
public final class HoldMessage implements IMessage {

    /** {@code null}: the game goes on. */
    public TickbreakProgress progress;

    /** Forge needs this one. It also is the last message. */
    public HoldMessage() {}

    public HoldMessage(TickbreakProgress progress) {
        this.progress = progress;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(progress != null);
        if (progress == null) return;
        ByteBufUtils.writeUTF8String(buf, progress.text);
        ByteBufUtils.writeUTF8String(buf, progress.countText);
        ByteBufUtils.writeUTF8String(buf, progress.image.toString());
        buf.writeInt(progress.done);
        buf.writeInt(progress.total);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        if (!buf.readBoolean()) return;
        String text = ByteBufUtils.readUTF8String(buf);
        String countText = ByteBufUtils.readUTF8String(buf);
        ResourceLocation image = new ResourceLocation(ByteBufUtils.readUTF8String(buf));
        progress = new TickbreakProgress(text, countText, image, buf.readInt(), buf.readInt());
    }

    public static final class Handler implements IMessageHandler<HoldMessage, IMessage> {

        @Override
        public IMessage onMessage(HoldMessage message, MessageContext context) {
            DayLib.proxy.receiveHold(message);
            return null;
        }
    }
}
