package com.snellefiets.daylib.tickbreak.client;

import net.minecraft.client.Minecraft;

import com.snellefiets.daylib.tickbreak.TickbreakConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** The countdown as the client knows it. The server puts it right every few seconds. */
public final class CountdownView {

    private static final int UNKNOWN = -1;
    private static final int TICKS_PER_SECOND = 20;

    private final Minecraft mc = Minecraft.getMinecraft();
    private int ticksLeft = UNKNOWN;

    public void receive(int ticksLeft) {
        this.ticksLeft = ticksLeft;
    }

    /** False as well if no mod on this server has registered a task. */
    boolean isVisible() {
        return ticksLeft != UNKNOWN && TickbreakConfig.showCountdown;
    }

    /** For example "12:34" or "0:07". */
    String time() {
        int seconds = (ticksLeft + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.theWorld == null) ticksLeft = UNKNOWN;
        else if (ticksLeft > 0 && !mc.isGamePaused()) ticksLeft--;
    }
}
