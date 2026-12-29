package com.snellefiets.daylib.tickday;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daylib.DayLib;

/** Tells everybody on the server in the chat. */
final class ChatReport implements ITickDayReport {

    private static final double NANOS_PER_MILLI = 1_000_000;

    private final MinecraftServer server;

    ChatReport(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public void finished(IChatComponent result, long workNanos) {
        IChatComponent line = new ChatComponentTranslation("daylib.tickday.result", result, toMillis(workNanos));
        if (!TickDayConfig.showResults) {
            DayLib.LOG.info(line.getUnformattedText());
            return;
        }
        line.getChatStyle()
            .setColor(EnumChatFormatting.GRAY);
        server.getConfigurationManager()
            .sendChatMsg(line);
    }

    /** Something was done, so it is never 0. */
    static long toMillis(long nanos) {
        return Math.max(1, Math.round(nanos / NANOS_PER_MILLI));
    }
}
