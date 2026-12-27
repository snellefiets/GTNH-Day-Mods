package com.snellefiets.daylift.platform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ForgeChunkManager;

import com.snellefiets.daylib.api.SavedChunks;
import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.Chunks;

/**
 * During a ride, keeps loaded what the lift needs: the surroundings of the platform, the power units and, for a call,
 * the whole route. Shortly after stopping it releases everything again.
 */
public final class ChunkTickets {

    private final EntityPlatform platform;
    private final List<ForgeChunkManager.Ticket> tickets = new ArrayList<>();
    private final NeededChunks needed = new NeededChunks();

    ChunkTickets(EntityPlatform platform) {
        this.platform = platform;
    }

    public static void register() {
        ForgeChunkManager.setForcedChunkLoadingCallback(DayLift.instance, ChunkTickets::fromSave);
    }

    /**
     * Whichever platform has a chunk ticket was driving when the world was saved, or had just stopped. If it goes on,
     * it gets further tickets.
     */
    private static void fromSave(List<ForgeChunkManager.Ticket> saved, World world) {
        for (ForgeChunkManager.Ticket ticket : saved) {
            if (ticket.getEntity() instanceof EntityPlatform platform) {
                platform.ride()
                    .chunkTickets()
                    .takeOver(ticket);
            } else {
                ForgeChunkManager.releaseTicket(ticket);
            }
        }
    }

    private void takeOver(ForgeChunkManager.Ticket ticket) {
        tickets.add(ticket);
        needed.keep();
        ForgeChunkManager.forceChunk(ticket, new ChunkCoordIntPair(platform.chunkCoordX, platform.chunkCoordZ));
    }

    // region Asking for chunks

    /** From now on it needs this too. If Forge does not allow all of it, only what is loaded anyway can be used. */
    void require(Iterable<BlockPos> positions) {
        Set<ChunkCoordIntPair> before = held();
        needed.setAlways(Chunks.of(positions));
        needed.keep();
        hold();
        letGo(before);
    }

    /**
     * The same, but all or nothing.
     *
     * @return false if Forge does not allow it. Then it holds what it held before
     */
    boolean tryRequire(Iterable<BlockPos> positions) {
        Set<ChunkCoordIntPair> before = held();
        Set<ChunkCoordIntPair> neededBefore = needed.always();
        needed.setAlways(Chunks.of(positions));
        boolean isComplete = hold();
        Set<ChunkCoordIntPair> touched = held();
        touched.addAll(before);
        if (isComplete) {
            needed.keep();
        } else {
            needed.setAlways(neededBefore);
            goBackTo(before);
        }
        letGo(touched);
        return isComplete;
    }

    private void goBackTo(Set<ChunkCoordIntPair> before) {
        if (before.isEmpty()) {
            returnTickets();
        } else {
            hold();
            returnUnused();
        }
    }

    /** Is it already holding what it needs for a ride? */
    boolean isActive() {
        return !tickets.isEmpty() && !needed.always()
            .isEmpty();
    }

    void release() {
        Set<ChunkCoordIntPair> before = held();
        returnTickets();
        needed.setAlways(Collections.emptySet());
        letGo(before);
    }

    // endregion
    // region Every tick

    void tickUnderway() {
        if (tickets.isEmpty()) return;
        needed.keep();
        if (needed.isIn(here())) return;
        Set<ChunkCoordIntPair> before = held();
        hold();
        letGo(before);
    }

    /** Something only happens here as long as chunks are still being held. */
    void tickStanding() {
        if (tickets.isEmpty()) return;
        needed.countDown();
        if (needed.isTimeOver()) release();
    }

    // endregion
    // region Tickets

    private ChunkCoordIntPair here() {
        return Chunks.of(platform.pos());
    }

    private WorldServer world() {
        return (WorldServer) platform.worldObj;
    }

    private Set<ChunkCoordIntPair> held() {
        Set<ChunkCoordIntPair> held = new HashSet<>();
        for (ForgeChunkManager.Ticket ticket : tickets) held.addAll(ticket.getChunkList());
        return held;
    }

    /**
     * Holds exactly what is needed now. What it held before stays loaded until {@link #letGo}.
     *
     * @return false if Forge does not allow all of it
     */
    private boolean hold() {
        needed.moveTo(here());
        Set<ChunkCoordIntPair> missing = needed.all();
        for (ForgeChunkManager.Ticket ticket : tickets) {
            for (ChunkCoordIntPair chunk : ticket.getChunkList()) {
                if (!missing.remove(chunk)) ForgeChunkManager.unforceChunk(ticket, chunk);
            }
        }
        for (ChunkCoordIntPair chunk : missing) {
            ForgeChunkManager.Ticket ticket = ticketWithRoom();
            if (ticket == null) return false;
            if (SavedChunks.load(world(), chunk)) ForgeChunkManager.forceChunk(ticket, chunk);
        }
        return true;
    }

    /** Those of them that nobody holds anymore. */
    private void letGo(Set<ChunkCoordIntPair> chunks) {
        for (ChunkCoordIntPair chunk : chunks) SavedChunks.release(world(), chunk);
    }

    /** @return null if Forge gives out no more */
    private ForgeChunkManager.Ticket ticketWithRoom() {
        for (ForgeChunkManager.Ticket ticket : tickets) {
            int held = ticket.getChunkList()
                .size();
            if (held < ticket.getChunkListDepth()) return ticket;
        }
        // The first one is bound to the platform. Only this way a call goes on by itself after loading the world
        boolean isFirst = tickets.isEmpty();
        ForgeChunkManager.Type type = isFirst ? ForgeChunkManager.Type.ENTITY : ForgeChunkManager.Type.NORMAL;
        ForgeChunkManager.Ticket added = ForgeChunkManager.requestTicket(DayLift.instance, platform.worldObj, type);
        if (added == null) return null;
        if (added.getChunkListDepth() == 0) {
            ForgeChunkManager.releaseTicket(added);
            return null;
        }
        if (isFirst) added.bindEntity(platform);
        tickets.add(added);
        return added;
    }

    /** Another lift may need them. The first one stays, it is bound to the platform. */
    private void returnUnused() {
        for (ForgeChunkManager.Ticket ticket : new ArrayList<>(tickets.subList(1, tickets.size()))) {
            if (!ticket.getChunkList()
                .isEmpty()) {
                continue;
            }
            ForgeChunkManager.releaseTicket(ticket);
            tickets.remove(ticket);
        }
    }

    private void returnTickets() {
        for (ForgeChunkManager.Ticket ticket : tickets) ForgeChunkManager.releaseTicket(ticket);
        tickets.clear();
    }

    // endregion
}
