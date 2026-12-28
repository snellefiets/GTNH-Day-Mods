package com.snellefiets.daywaterflows.pump;

import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.snellefiets.daywaterflows.flow.LiquidFlow;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** What Forge reports about pumps. The class is registered in init, on both event buses. */
public final class PumpEvents {

    /** {@code null} until something breaks a block where it flows. */
    private PumpFeeder feeder;

    /** Asked last: What a protection mod forbids does not even get here. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void breaking(BlockEvent.BreakEvent event) {
        LiquidFlow flow = LiquidFlow.of(event.world);
        if (flow == null) {
            return;
        }
        if (feeder == null || !feeder.isFor(flow.world)) {
            feeder = new PumpFeeder(flow);
        }
        feeder.ask(event);
    }

    /** Only what the pumps have done themselves has happened by then. The players' clicks come later. */
    @SubscribeEvent
    public void worldTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.END && isFeeding(event.world)) {
            feeder.tickEnd();
        }
    }

    @SubscribeEvent
    public void worldUnloaded(WorldEvent.Unload event) {
        if (isFeeding(event.world)) {
            feeder = null;
        }
    }

    private boolean isFeeding(World world) {
        return feeder != null && feeder.isFor(world);
    }
}
