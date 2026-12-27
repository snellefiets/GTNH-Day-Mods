package com.snellefiets.daylib.tickbreak;

import net.minecraft.server.MinecraftServer;

import com.snellefiets.daylib.tickbreak.network.HoldMessage;
import com.snellefiets.daylib.tickbreak.network.TickbreakNetwork;

/**
 * For a server with several players and a world that is open to LAN. The server stands still by itself while its tick
 * lasts, and tells the clients to do the same.
 */
public final class SharedHold implements TickbreakHold {

    private static final long NANOS_BETWEEN_MESSAGES = 200_000_000;
    private static final long NAP_MILLIS = 100;

    private final MinecraftServer server;
    private TickbreakProgress shown;
    private long lastMessage;

    public SharedHold(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public void begin(TickbreakProgress first) {
        send(first);
    }

    @Override
    public void show(TickbreakProgress progress) {
        if (!progress.isSameTask(shown) || System.nanoTime() - lastMessage >= NANOS_BETWEEN_MESSAGES) send(progress);
        else shown = progress;
    }

    @Override
    public void rest(long millis) {
        send(shown);
        long end = System.nanoTime() + millis * 1_000_000;
        while (System.nanoTime() < end && ServerLoop.sleep(server, Math.min(millis, NAP_MILLIS))) show(shown);
    }

    @Override
    public void end() {
        TickbreakNetwork.CHANNEL.sendToAll(new HoldMessage());
        ServerLoop.limitCatchingUp(server);
    }

    private void send(TickbreakProgress progress) {
        shown = progress;
        lastMessage = System.nanoTime();
        TickbreakNetwork.CHANNEL.sendToAll(new HoldMessage(progress));
    }
}
