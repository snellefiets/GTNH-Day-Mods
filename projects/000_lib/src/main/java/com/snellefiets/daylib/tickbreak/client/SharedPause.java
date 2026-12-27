package com.snellefiets.daylib.tickbreak.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.NetworkManager;

import com.snellefiets.daylib.tickbreak.TickbreakProgress;
import com.snellefiets.daylib.tickbreak.network.AliveMessage;
import com.snellefiets.daylib.tickbreak.network.HoldMessage;
import com.snellefiets.daylib.tickbreak.network.TickbreakNetwork;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Several players: Minecraft knows no pause there, so the client stops itself for as long as the server says. Otherwise
 * the player would go on walking and falling while the server stands still.
 */
public final class SharedPause {

    private static final long NANOS_BETWEEN_MESSAGES = 1_000_000_000;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ScreenSwap swap = new ScreenSwap();

    private TickbreakProgress progress;
    private float partialTicks;
    private long lastMessage;

    /** On the client thread. */
    public void receive(HoldMessage message) {
        progress = message.progress;
        if (progress == null) {
            if (swap.isCovering()) swap.uncover();
        } else if (!swap.isCovering()) {
            partialTicks = GameInternals.timer(mc).renderPartialTicks;
            swap.cover(() -> progress);
        }
    }

    public boolean isWaiting() {
        return swap.isCovering();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !swap.isCovering()) return;
        NetworkManager connection = mc.getNetHandler() == null ? null
            : mc.getNetHandler()
                .getNetworkManager();
        if (mc.theWorld == null || connection == null || !connection.isChannelOpen()) {
            swap.uncover();
            return;
        }
        // A paused client does not do this by itself. The message that ends the waiting is among them
        connection.processReceivedPackets();
        if (!swap.isCovering()) return;
        GameInternals.pauseClient(mc);
        if (System.nanoTime() - lastMessage >= NANOS_BETWEEN_MESSAGES) {
            lastMessage = System.nanoTime();
            TickbreakNetwork.CHANNEL.sendToServer(new AliveMessage());
        }
    }

    /** Otherwise everything that was just moving would tremble. */
    @SubscribeEvent
    public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START && swap.isCovering())
            GameInternals.timer(mc).renderPartialTicks = partialTicks;
    }
}
