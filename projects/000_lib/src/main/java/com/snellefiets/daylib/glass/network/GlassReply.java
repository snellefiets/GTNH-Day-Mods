package com.snellefiets.daylib.glass.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.api.Inspection;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What all mods have to say about a block. Empty if there is nothing to say. */
public final class GlassReply implements IMessage {

    public ChunkCoordinates at;
    public List<Inspection> inspections;

    /** Forge needs this one. */
    public GlassReply() {}

    public GlassReply(ChunkCoordinates at, List<Inspection> inspections) {
        this.at = at;
        this.inspections = inspections;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        Position.write(buf, at);
        buf.writeInt(inspections.size());
        for (Inspection inspection : inspections) write(buf, inspection);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        at = Position.read(buf);
        int count = buf.readInt();
        inspections = new ArrayList<>();
        for (int i = 0; i < count; i++) inspections.add(readInspection(buf));
    }

    private static void write(ByteBuf buf, Inspection inspection) {
        ByteBufUtils.writeItemStack(buf, inspection.subject());
        write(buf, inspection.brief());
        buf.writeInt(
            inspection.sections()
                .size());
        for (Inspection.Section section : inspection.sections()) {
            write(buf, section.title());
            write(buf, section.lines());
        }
    }

    private static Inspection readInspection(ByteBuf buf) {
        Inspection inspection = new Inspection(ByteBufUtils.readItemStack(buf));
        for (IChatComponent line : readLines(buf)) inspection.brief(line);
        int sections = buf.readInt();
        for (int i = 0; i < sections; i++) {
            Inspection.Section section = inspection.section(readLine(buf));
            for (IChatComponent line : readLines(buf)) section.line(line);
        }
        return inspection;
    }

    private static void write(ByteBuf buf, List<IChatComponent> lines) {
        buf.writeInt(lines.size());
        for (IChatComponent line : lines) write(buf, line);
    }

    private static List<IChatComponent> readLines(ByteBuf buf) {
        List<IChatComponent> lines = new ArrayList<>();
        int count = buf.readInt();
        for (int i = 0; i < count; i++) lines.add(readLine(buf));
        return lines;
    }

    private static void write(ByteBuf buf, IChatComponent line) {
        ByteBufUtils.writeUTF8String(buf, IChatComponent.Serializer.func_150696_a(line));
    }

    private static IChatComponent readLine(ByteBuf buf) {
        return IChatComponent.Serializer.func_150699_a(ByteBufUtils.readUTF8String(buf));
    }

    public static final class Handler implements IMessageHandler<GlassReply, IMessage> {

        @Override
        public IMessage onMessage(GlassReply message, MessageContext context) {
            DayLib.proxy.receiveInspection(message);
            return null;
        }
    }
}
