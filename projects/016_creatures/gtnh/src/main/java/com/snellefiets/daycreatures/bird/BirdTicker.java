package com.snellefiets.daycreatures.bird;

import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** What happens in a world for all birds together. */
public final class BirdTicker {

    private final BirdSpawner spawner = new BirdSpawner();

    public static void register() {
        BirdTicker ticker = new BirdTicker();
        FMLCommonHandler.instance()
            .bus()
            .register(ticker);
        MinecraftForge.EVENT_BUS.register(ticker);
    }

    @SubscribeEvent
    public void onTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || world.isRemote) return;
        if (world.provider.dimensionId == 0) spawner.tick(world);
        Aviary aviary = Aviary.known(world);
        if (aviary != null) aviary.tick();
    }

    /**
     * Minecraft lets nobody move within 32 blocks of the border of the loaded world. But that is where they come from.
     */
    @SubscribeEvent
    public void onCanUpdate(EntityEvent.CanUpdate event) {
        if (event.entity instanceof EntityBird && ((EntityBird) event.entity).isWild()) event.canUpdate = true;
    }

    @SubscribeEvent
    public void onUnload(WorldEvent.Unload event) {
        if (!event.world.isRemote) Aviary.forget(event.world);
    }
}
