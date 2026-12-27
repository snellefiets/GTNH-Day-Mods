package com.snellefiets.daylib.tickbreak.client;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;

import com.snellefiets.daylib.tickbreak.ServerLoop;
import com.snellefiets.daylib.tickbreak.TickbreakHold;
import com.snellefiets.daylib.tickbreak.TickbreakProgress;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * A single player: server and client run in the same game. The server waits in the middle of its tick, the client uses
 * the pause of Minecraft. Packets do not arrive in a paused game, so both look at the same fields instead.
 */
public final class SoloPause implements TickbreakHold {

    private enum Phase {
        IDLE,
        RUNNING,
        DONE
    }

    /** If the client hangs, the server does not wait for it any longer than this. */
    private static final long MILLIS_TO_WAIT_FOR_CLIENT = 2000;
    /** Meanwhile the missed ticks of the server run, and in a paused game they do nothing. */
    private static final long NANOS_TO_CATCH_UP = 100_000_000;
    private static final long NAP_MILLIS = 5;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ScreenSwap swap = new ScreenSwap();

    private volatile MinecraftServer server;
    private volatile TickbreakProgress progress;
    private volatile Phase phase = Phase.IDLE;
    private volatile long doneAt;

    public SoloPause on(MinecraftServer server) {
        this.server = server;
        return this;
    }

    // Server thread -------------------------------------------------------------------------------

    @Override
    public void begin(TickbreakProgress first) {
        progress = first;
        phase = Phase.RUNNING;
        long end = System.nanoTime() + MILLIS_TO_WAIT_FOR_CLIENT * 1_000_000;
        while (!mc.isGamePaused() && System.nanoTime() < end && ServerLoop.sleep(server, NAP_MILLIS));
    }

    @Override
    public void show(TickbreakProgress progress) {
        this.progress = progress;
    }

    @Override
    public void rest(long millis) {
        long end = System.nanoTime() + millis * 1_000_000;
        while (System.nanoTime() < end && ServerLoop.sleep(server, NAP_MILLIS));
    }

    @Override
    public void end() {
        if (mc.isGamePaused()) {
            GameInternals.rememberPause(server);
            ServerLoop.allowCatchingUp(server);
        }
        doneAt = System.nanoTime();
        phase = Phase.DONE;
    }

    // Client thread -------------------------------------------------------------------------------

    /** Right after this, Minecraft looks at the open window and decides whether the game is paused. */
    @SubscribeEvent
    public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END || phase == Phase.IDLE) return;
        if (phase == Phase.RUNNING) {
            if (!swap.isCovering() && mc.theWorld != null && mc.thePlayer != null) swap.cover(() -> progress);
        } else if (!swap.isCovering() || System.nanoTime() - doneAt >= NANOS_TO_CATCH_UP) {
            if (swap.isCovering()) swap.uncover();
            phase = Phase.IDLE;
        }
    }
}
