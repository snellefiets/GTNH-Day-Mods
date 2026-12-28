package com.snellefiets.daylib.glass.client;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import net.minecraft.util.ChunkCoordinates;

import com.snellefiets.daylib.api.Inspection;
import com.snellefiets.daylib.glass.network.GlassReply;

/** Asks the server again and again about the one block the player is looking at. */
public final class GlassLook {

    private static final long NANOS_BETWEEN_QUESTIONS = 500_000_000;
    /** Walking along a bed, the box would flicker if it was gone until the next answer. */
    private static final long NANOS_FOR_OLD_ANSWER = 300_000_000;

    private final Consumer<ChunkCoordinates> server;
    private final LongSupplier clock;

    private ChunkCoordinates target;
    private long targetSince;
    private long askedAt;
    private GlassReply reply;

    /** @param clock in nanoseconds */
    public GlassLook(Consumer<ChunkCoordinates> server, LongSupplier clock) {
        this.server = server;
        this.clock = clock;
    }

    /** Call it as long as the player is looking there. */
    void lookAt(ChunkCoordinates block) {
        long now = clock.getAsLong();
        boolean isNew = !block.equals(target);
        if (isNew) {
            target = block;
            targetSince = now;
        }
        if (isNew || now - askedAt >= NANOS_BETWEEN_QUESTIONS) {
            askedAt = now;
            server.accept(block);
        }
    }

    void lookAway() {
        target = null;
        reply = null;
    }

    public void receive(GlassReply message) {
        reply = message;
    }

    /** @return empty until the server has answered */
    List<Inspection> seen() {
        if (reply == null || target == null) return Collections.emptyList();
        boolean isFresh = clock.getAsLong() - targetSince < NANOS_FOR_OLD_ANSWER;
        return isAnswered() || isFresh ? reply.inspections : Collections.emptyList();
    }

    /** Has the server said that there is nothing to see? */
    boolean isNothingThere() {
        return isAnswered() && reply.inspections.isEmpty();
    }

    private boolean isAnswered() {
        return reply != null && reply.at.equals(target);
    }
}
