package com.snellefiets.daylib;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;

import com.snellefiets.daylib.client.PowerUnitModel;
import com.snellefiets.daylib.tickbreak.TickbreakHold;
import com.snellefiets.daylib.tickbreak.client.CountdownLine;
import com.snellefiets.daylib.tickbreak.client.CountdownView;
import com.snellefiets.daylib.tickbreak.client.SharedPause;
import com.snellefiets.daylib.tickbreak.client.SoloPause;
import com.snellefiets.daylib.tickbreak.network.HoldMessage;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventBus;

/**
 * Runs on the client only: renderers, keys, GUIs. Classes from net.minecraft.client may only be used from here, they do
 * not exist on a server.
 */
public class ClientProxy extends CommonProxy {

    private final CountdownView countdown = new CountdownView();
    private final SoloPause soloPause = new SoloPause();
    private final SharedPause sharedPause = new SharedPause();

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        PowerUnitModel.register();
    }

    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        super.loadComplete(event);
        EventBus bus = FMLCommonHandler.instance()
            .bus();
        bus.register(countdown);
        bus.register(soloPause);
        bus.register(sharedPause);
        if (Loader.isModLoaded("InGameInfoXML")) bus.register(new CountdownLine(countdown));
    }

    @Override
    public TickbreakHold tickbreakHold(MinecraftServer server) {
        boolean alone = server instanceof IntegratedServer solo && !solo.getPublic();
        return alone ? soloPause.on(server) : super.tickbreakHold(server);
    }

    @Override
    public void receiveCountdown(int ticksLeft) {
        onClientThread(() -> countdown.receive(ticksLeft));
    }

    @Override
    public void receiveHold(HoldMessage message) {
        onClientThread(() -> sharedPause.receive(message));
    }

    /** Messages arrive on the thread of the network, except when the client handles its packets itself. */
    private static void onClientThread(Runnable task) {
        Minecraft.getMinecraft()
            .func_152344_a(task);
    }
}
