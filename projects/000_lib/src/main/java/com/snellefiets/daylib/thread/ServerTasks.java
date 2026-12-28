package com.snellefiets.daylib.thread;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Runs at the end of every server tick what other threads have handed in. */
public final class ServerTasks {

    private static final Queue<Runnable> WAITING = new ConcurrentLinkedQueue<>();

    public static void add(Runnable task) {
        WAITING.add(task);
    }

    @SubscribeEvent
    public void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        for (Runnable next = WAITING.poll(); next != null; next = WAITING.poll()) next.run();
    }
}
