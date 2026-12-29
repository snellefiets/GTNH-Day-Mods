package com.snellefiets.daylib.tickday;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

import com.snellefiets.daylib.tickday.network.CountdownMessage;
import com.snellefiets.daylib.tickday.network.TickDayNetwork;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Counts the played ticks on the server. As long as no mod has registered a task, it does nothing. */
public final class TickDayEvents {

    private static final int TICKS_BETWEEN_MESSAGES = 100;

    private final TimeAccount account = new TimeAccount();
    /** {@code null}: nothing to do until the next Tick Day. */
    private TickDayRun run;
    private int sinceMessage;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TickDayTasks.all()
            .isEmpty()) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        // Also without a player, so that nothing stays half finished
        if (run != null) work(server);
        if (server.getCurrentPlayerCount() > 0) count(server);
    }

    private void work(MinecraftServer server) {
        account.beginTick(MathHelper.average(server.tickTimeArray));
        run.work(account);
        if (run.isFinished()) run = null;
    }

    private void count(MinecraftServer server) {
        TickDayData data = TickDayData.of(server);
        TickDayClock clock = data.clock;
        switch (clock.tick(run == null)) {
            case WARNING -> warn(server, clock);
            case TICK_DAY -> begin(server, clock);
            default -> {}
        }
        data.markDirty();
        if (++sinceMessage >= TICKS_BETWEEN_MESSAGES) sendCountdown(clock);
    }

    private void begin(MinecraftServer server, TickDayClock clock) {
        run = new TickDayRun(server, TickDayTasks.all(), new ChatReport(server), System::nanoTime);
        clock.restart();
        sendCountdown(clock);
    }

    /** Call this before the world is saved for the last time. */
    public void serverStopping() {
        if (run != null) run.finishBeforeSaving();
        run = null;
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (TickDayTasks.all()
            .isEmpty() || !(event.player instanceof EntityPlayerMP player)) {
            return;
        }
        TickDayNetwork.CHANNEL
            .sendTo(new CountdownMessage(TickDayData.of(MinecraftServer.getServer()).clock.ticksLeft()), player);
    }

    private void sendCountdown(TickDayClock clock) {
        sinceMessage = 0;
        TickDayNetwork.sendCountdown(clock.ticksLeft());
    }

    private static void warn(MinecraftServer server, TickDayClock clock) {
        if (!TickDayConfig.announce || !isThereWork(server)) return;
        ChatComponentTranslation text = new ChatComponentTranslation("daylib.tickday.announce", clock.secondsLeft());
        text.getChatStyle()
            .setColor(EnumChatFormatting.YELLOW);
        server.getConfigurationManager()
            .sendChatMsg(text);
    }

    private static boolean isThereWork(MinecraftServer server) {
        for (TickDayTasks.Entry entry : TickDayTasks.all()) if (entry.hasWork(server)) return true;
        return false;
    }
}
