package com.snellefiets.daywaterflows.overworld;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.DimensionManager;

import com.snellefiets.daywaterflows.chat.Announcer;
import com.snellefiets.daywaterflows.chat.ChatMessages;
import com.snellefiets.daywaterflows.displacement.Leftovers;
import com.snellefiets.daywaterflows.displacement.LiquidReplacement;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.leveling.ControlTicker;
import com.snellefiets.daywaterflows.leveling.PlayerCheck;
import com.snellefiets.daywaterflows.messenger.LoadedSurfaces;
import com.snellefiets.daywaterflows.messenger.Messengers;
import com.snellefiets.daywaterflows.sealing.Sealing;

/**
 * The overworld with everything the mod does in it. The parts do not know each other, only here it is decided who has
 * a turn when.
 * <p>
 * Only the server thread uses this class.
 */
public final class Overworld {

    /** Until this much of the time is used, sealing may run. */
    private static final double UNTIL_SEALING = 0.25;
    /** After that it is the turn of the near blocks up to here. */
    private static final double UNTIL_NEAR = 0.75;
    /** And up to here that of the runners nearby. */
    private static final double UNTIL_NEAR_RUNNERS = 0.85;
    /** Then that of the messengers. The far blocks and runners are sure to get the rest. */
    private static final double UNTIL_MESSENGERS = 0.92;

    /** Client threads also ask, but they only ever get {@code null}. */
    private static volatile Overworld current;

    public final LiquidFlow flow;
    /** What has no room at the moment. */
    public final Leftovers leftovers;
    public final LiquidReplacement replacement;
    public final Sealing sealing;
    public final Messengers messengers;
    private final Announcer announcer = new Announcer();
    private final ControlTicker controlTicker;
    private final PlayerCheck playerCheck;
    /**
     * Do the runners go first in the distance this time? If the time is not enough for everything, each is hit equally
     * often this way.
     */
    private boolean isRunnersFirst;

    private Overworld(WorldServer world) {
        flow = LiquidFlow.open(world);
        leftovers = new Leftovers(flow);
        replacement = new LiquidReplacement(flow, leftovers);
        sealing = new Sealing(flow, announcer, announcer::isAnyoneListening);
        messengers = new Messengers(new LoadedSurfaces(flow, sealing.leaks::holdsBack), flow.rules);
        controlTicker = new ControlTicker(flow, sealing.leaks::holdsBack);
        playerCheck = new PlayerCheck(flow);
    }

    /** {@code null} on the client, in every other dimension and in worlds that a mod only fakes. */
    public static Overworld of(World world) {
        Overworld overworld = current;
        return overworld != null && overworld.flow.world == world ? overworld : null;
    }

    /**
     * Chunks already come before Forge knows the world. That is why the first chunk opens it.
     *
     * @return {@code null} on the client and in every other dimension
     */
    private static Overworld getOrOpen(World world) {
        if (!(world instanceof WorldServer server) || !LiquidFlow.isOverworld(world)) {
            return null;
        }
        if (current == null || current.flow.world != server) {
            if (current != null && current.flow.world == DimensionManager.getWorld(world.provider.dimensionId)) {
                // Beside the real overworld there is one running that a mod rebuilds with the same number
                return null;
            }
            current = new Overworld(server);
        }
        return current;
    }

    static void close(World world) {
        if (of(world) != null) {
            LiquidFlow.close();
            current = null;
        }
    }

    // Chunks ----------------------------------------------------------------------------------

    /** With a saved chunk this comes before {@link #chunkLoaded}. */
    static void chunkRead(World world, Chunk chunk, NBTTagCompound file) {
        Overworld overworld = getOrOpen(world);
        if (overworld != null) {
            overworld.flow.chunkRead(chunk, file);
        }
    }

    static void chunkLoaded(World world, Chunk chunk) {
        Overworld overworld = getOrOpen(world);
        if (overworld != null) {
            overworld.add(chunk);
        }
    }

    private void add(Chunk chunk) {
        ChunkData data = flow.chunkLoaded(chunk);
        leftovers.chunkLoaded(data);
        sealing.chunkLoaded(data);
    }

    void chunkUnloaded(Chunk chunk) {
        ChunkData gone = flow.chunkUnloaded(chunk);
        if (gone != null) {
            leftovers.chunkUnloaded(gone);
            sealing.chunkUnloaded(gone);
            gone.chunk = null;
        }
    }

    // Tick ------------------------------------------------------------------------------------

    static void tick() {
        if (current != null) {
            current.work();
        }
    }

    /**
     * Everything the mod does in one tick. Each part stops as soon as the clock says so and goes on there in the next
     * tick.
     */
    private void work() {
        flow.clock.begin();
        flow.nearAndFar.update();
        if (flow.switches.refresh()) {
            switchOver();
        }
        announcer.tick();
        if (flow.switches.isAllStopped()) {
            // What someone has just displaced still looks for a first place
            leftovers.findFirstRoom();
        } else {
            workInTurn();
        }
        flow.clock.end();
    }

    /**
     * From now on something else is running than before. Active blocks and leftovers are still marked. Everything else
     * that had been started begins anew.
     */
    private void switchOver() {
        for (ChunkData data : flow.loaded.all()) {
            data.columns.lookAgain();
        }
        leftovers.switchOver();
        sealing.switchOver();
        messengers.callBack();
    }

    /** So that none starves the others, each first gets only a part of the time. */
    private void workInTurn() {
        if (sealing.leaks.beginJob()) {
            announcer.say(ChatMessages.text("sealing_first"));
        }
        flow.rounds.tick();
        leftovers.findFirstRoom();
        sealing.leaks.countTick();
        flow.clock.until(UNTIL_SEALING);
        flow.borders.tick();
        sealing.tick();
        flow.clock.until(UNTIL_NEAR);
        flow.rounds.calculateNear();
        flow.clock.until(UNTIL_NEAR_RUNNERS);
        leftovers.lookAgain();
        playerCheck.tick();
        controlTicker.tick();
        controlTicker.checkNear();
        flow.clock.until(UNTIL_MESSENGERS);
        messengers.tick(flow.clock::isUp);
        flow.clock.until(1);
        workFar();
        // If there is still time, it goes on here
        flow.borders.tick();
        sealing.tick();
        flow.rounds.calculateNear();
    }

    private void workFar() {
        isRunnersFirst = !isRunnersFirst;
        if (isRunnersFirst) {
            controlTicker.checkFar();
            flow.rounds.calculateFar();
        } else {
            flow.rounds.calculateFar();
            controlTicker.checkFar();
        }
    }
}
