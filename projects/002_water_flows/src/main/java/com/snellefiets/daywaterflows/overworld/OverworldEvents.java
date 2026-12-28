package com.snellefiets.daywaterflows.overworld;

import net.minecraft.block.BlockIce;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.snellefiets.daywaterflows.flow.LiquidConversion;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** What Forge reports. The class is registered in init, on both event buses. */
public final class OverworldEvents {

    @SubscribeEvent
    public void chunkRead(ChunkDataEvent.Load event) {
        Overworld.chunkRead(event.world, event.getChunk(), event.getData());
    }

    /** Also when unloading and when shutting down, always after {@link #chunkUnloaded}. */
    @SubscribeEvent
    public void chunkSaved(ChunkDataEvent.Save event) {
        LiquidFlow flow = LiquidFlow.of(event.world);
        if (flow != null) {
            flow.chunkSaved(event.getChunk(), event.getData());
        }
    }

    @SubscribeEvent
    public void chunkLoaded(ChunkEvent.Load event) {
        Overworld.chunkLoaded(event.world, event.getChunk());
    }

    @SubscribeEvent
    public void chunkUnloaded(ChunkEvent.Unload event) {
        Overworld overworld = Overworld.of(event.world);
        if (overworld != null) {
            overworld.chunkUnloaded(event.getChunk());
        }
    }

    @SubscribeEvent
    public void worldUnloaded(WorldEvent.Unload event) {
        Overworld.close(event.world);
    }

    /** Only at the very end: Minecraft processes the players' clicks after the worlds. */
    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Overworld.tick();
        }
    }

    /** Also comes for ice, although nothing drops out there. The block itself is already gone by then. */
    @SubscribeEvent
    public void broken(BlockEvent.HarvestDropsEvent event) {
        if (event.block instanceof BlockIce && event.harvester != null && !event.isSilkTouching) {
            LiquidConversion.iceBroken(event.world, event.x, event.y, event.z);
        }
    }
}
