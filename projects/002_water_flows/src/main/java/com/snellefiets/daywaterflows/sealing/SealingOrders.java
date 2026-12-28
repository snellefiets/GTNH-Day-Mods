package com.snellefiets.daywaterflows.sealing;

import java.util.LinkedHashSet;
import java.util.Set;

import com.snellefiets.daywaterflows.flow.ChunkData;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

/**
 * Which chunks someone has ordered to be looked through, what has come out of it so far, and who hears of it. All
 * orders
 * that run at the same time count together.
 */
final class SealingOrders {

    private final ReferenceOpenHashSet<ChunkData> wanted = new ReferenceOpenHashSet<>();
    /** Here lies what has run out of the closed leaks. If a lake is still draining here, it has a leak itself. */
    private final ReferenceOpenHashSet<ChunkData> secondLook = new ReferenceOpenHashSet<>();
    private SealingResult.Counter counter = new SealingResult.Counter();
    /** They have ordered it and still wait for an answer. */
    private final Set<SealingListener> waiting = new LinkedHashSet<>();
    /** They already had their answer, and hear it if the second look still finds something. */
    private final Set<SealingListener> later = new LinkedHashSet<>();
    private boolean isSecondLook;

    // Ordering --------------------------------------------------------------------------------

    void want(ChunkData data) {
        wanted.add(data);
    }

    /** One that was ordered cannot be looked through. */
    void skip() {
        counter.addMissing(1);
    }

    void answerTo(SealingListener listener) {
        addNewest(waiting, listener);
    }

    /** Only the newest one of a player who has logged in again reaches them. */
    private static void addNewest(Set<SealingListener> listeners, SealingListener added) {
        listeners.remove(added);
        listeners.add(added);
    }

    int wantedCount() {
        return wanted.size();
    }

    boolean isWanted(ChunkData data) {
        return wanted.contains(data);
    }

    void beginSecondLook() {
        isSecondLook = true;
    }

    void lookAgain(ChunkData data) {
        secondLook.add(data);
    }

    boolean isSecondLook(ChunkData data) {
        return secondLook.contains(data);
    }

    // Working ---------------------------------------------------------------------------------

    SealingResult.Counter counter() {
        return counter;
    }

    void done(ChunkData data) {
        wanted.remove(data);
        secondLook.remove(data);
    }

    void unloaded(ChunkData gone) {
        secondLook.remove(gone);
        if (wanted.remove(gone)) {
            skip();
        }
    }

    /** Nobody can get a turn anymore. What is left counts as skipped and does not get one later either. */
    void finish() {
        counter.addMissing(wanted.size());
        wanted.clear();
        secondLook.clear();
        answer();
        counter = new SealingResult.Counter();
        isSecondLook = false;
    }

    private void answer() {
        SealingResult result = counter.firstLook();
        Set<SealingListener> answered = new LinkedHashSet<>(waiting);
        waiting.clear();
        if (isSecondLook && result.hasLeaks()) {
            later.stream()
                .filter(listener -> !answered.contains(listener))
                .forEach(listener -> listener.sealed(counter.secondLook()));
        }
        if (result.blocks > 0) {
            // There will be another look at what has run out of these leaks
            answered.forEach(listener -> addNewest(later, listener));
        } else if (isSecondLook) {
            later.clear();
        }
        for (SealingListener listener : answered) {
            listener.sealed(result);
        }
    }
}
