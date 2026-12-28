package com.snellefiets.daylib.glass.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.Inspection;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

class GlassReplyTest {

    private static GlassReply sent(GlassReply reply) {
        ByteBuf buf = Unpooled.buffer();
        reply.toBytes(buf);
        GlassReply received = new GlassReply();
        received.fromBytes(buf);
        assertFalse(buf.isReadable());
        return received;
    }

    private static IChatComponent red(String key, Object... values) {
        return new ChatComponentTranslation(key, values).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED));
    }

    @Test
    void everythingArrives() {
        Inspection crop = new Inspection(null).brief(red("needs", 2, new ChatComponentTranslation("days", 3)))
            .brief(new ChatComponentText("second"));
        crop.section(new ChatComponentText("Now"))
            .line(new ChatComponentText("a"))
            .line(new ChatComponentText("b"));
        crop.section(new ChatComponentText("Empty"));
        Inspection pipe = new Inspection(null).brief(new ChatComponentText("pipe"));

        GlassReply received = sent(
            new GlassReply(new ChunkCoordinates(-30_000_000, 255, 7), Arrays.asList(crop, pipe)));

        assertEquals(new ChunkCoordinates(-30_000_000, 255, 7), received.at);
        assertEquals(2, received.inspections.size());
        Inspection first = received.inspections.get(0);
        ChatComponentTranslation line = (ChatComponentTranslation) first.brief()
            .get(0);
        assertEquals("needs", line.getKey());
        assertEquals("2", String.valueOf(line.getFormatArgs()[0]));
        assertEquals("days", ((ChatComponentTranslation) line.getFormatArgs()[1]).getKey());
        assertEquals(
            EnumChatFormatting.RED,
            line.getChatStyle()
                .getColor());
        assertEquals(
            2,
            first.brief()
                .size());
        assertEquals(
            2,
            first.sections()
                .size());
        Inspection.Section now = first.sections()
            .get(0);
        assertEquals(
            "Now",
            now.title()
                .getUnformattedText());
        assertEquals(
            "b",
            now.lines()
                .get(1)
                .getUnformattedText());
        assertTrue(
            first.sections()
                .get(1)
                .lines()
                .isEmpty());
        assertEquals(
            "pipe",
            received.inspections.get(1)
                .brief()
                .get(0)
                .getUnformattedText());
    }

    @Test
    void nothingToSayArrivesAsWell() {
        assertTrue(sent(new GlassReply(new ChunkCoordinates(1, 2, 3), Collections.emptyList())).inspections.isEmpty());
    }

    @Test
    void theQuestionArrives() {
        ByteBuf buf = Unpooled.buffer();
        new GlassRequest(new ChunkCoordinates(-5, 64, 9)).toBytes(buf);
        GlassRequest received = new GlassRequest();
        received.fromBytes(buf);
        ByteBuf again = Unpooled.buffer();
        received.toBytes(again);
        assertEquals(new ChunkCoordinates(-5, 64, 9), Position.read(again));
    }
}
