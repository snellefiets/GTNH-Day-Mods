package com.snellefiets.daylib.tickbreak;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.tickbreak.network.CountdownMessage;
import com.snellefiets.daylib.tickbreak.network.TickbreakNetwork;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Counts the played ticks on the server. As long as no mod has registered a task, it does nothing. */
public final class TickbreakEvents {

    private static final int TICKS_BETWEEN_MESSAGES = 100;
    /** Before that the client may still be loading the world and could not show the window. */
    private static final int TICKS_AFTER_JOINING = 100;

    private int sinceMessage;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TickbreakTasks.all()
            .isEmpty()) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server.getCurrentPlayerCount() == 0) return;

        TickbreakData data = TickbreakData.of(server);
        TickbreakClock clock = data.clock;
        switch (clock.tick(arePlayersReady(server))) {
            case WARNING -> warn(server, clock);
            case TICKBREAK -> run(server, clock);
            default -> {}
        }
        data.markDirty();
        if (++sinceMessage >= TICKS_BETWEEN_MESSAGES) sendCountdown(clock);
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (TickbreakTasks.all()
            .isEmpty() || !(event.player instanceof EntityPlayerMP player)) {
            return;
        }
        TickbreakNetwork.CHANNEL
            .sendTo(new CountdownMessage(TickbreakData.of(MinecraftServer.getServer()).clock.ticksLeft()), player);
    }

    private void sendCountdown(TickbreakClock clock) {
        sinceMessage = 0;
        TickbreakNetwork.sendCountdown(clock.ticksLeft());
    }

    private void warn(MinecraftServer server, TickbreakClock clock) {
        clock.setAnnounced(isThereWork(server));
        if (!clock.isAnnounced() || !TickbreakConfig.announce) return;
        ChatComponentTranslation text = new ChatComponentTranslation("daylib.tickbreak.announce", clock.secondsLeft());
        text.getChatStyle()
            .setColor(EnumChatFormatting.YELLOW);
        server.getConfigurationManager()
            .sendChatMsg(text);
    }

    private void run(MinecraftServer server, TickbreakClock clock) {
        boolean visible = clock.isAnnounced() || clock.isForced() && isThereWork(server);
        TickbreakHold hold = visible ? DayLib.proxy.tickbreakHold(server) : null;
        long windowMillis = Math.round(TickbreakConfig.windowSeconds * 1000);
        try {
            new TickbreakRun(server, TickbreakTasks.all(), hold, windowMillis, TickbreakEvents::millis).run();
        } finally {
            clock.restart();
            sendCountdown(clock);
        }
    }

    private static long millis() {
        return System.nanoTime() / 1_000_000;
    }

    private static boolean isThereWork(MinecraftServer server) {
        for (TickbreakTasks.Entry entry : TickbreakTasks.all()) if (entry.hasWork(server)) return true;
        return false;
    }

    private static boolean arePlayersReady(MinecraftServer server) {
        @SuppressWarnings("unchecked")
        List<EntityPlayerMP> players = server.getConfigurationManager().playerEntityList;
        for (EntityPlayerMP player : players) if (player.ticksExisted < TICKS_AFTER_JOINING) return false;
        return true;
    }
}
