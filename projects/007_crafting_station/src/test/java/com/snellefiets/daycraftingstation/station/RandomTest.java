package com.snellefiets.daycraftingstation.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;

/** No click makes anything disappear, nothing is duplicated, and the client sees what is there. */
class RandomTest {

    private static final int FIRST = 0;
    private static final int GAMES = 400;
    private static final int CLICKS = 500;
    /** So many are in the message when something is wrong. */
    private static final int SHOWN_STEPS = 30;

    private final AtomicInteger clicks = new AtomicInteger();
    private final AtomicInteger disagreements = new AtomicInteger();
    private final AtomicInteger barrels = new AtomicInteger();
    private final AtomicInteger piles = new AtomicInteger();

    /**
     * The games do not depend on each other, their clicks run in parallel. They are set up one after another, because
     * StorageRule only knows one server in the game. The number determines every roll.
     */
    @Test
    void nothingDisappears() {
        playAll(this::play);
    }

    /** In the pack the server needs a whole tick for some clicks, and the client keeps clicking meanwhile. */
    @Test
    void nothingDisappearsOnASlowConnection() {
        playAll(this::playSlowly);
    }

    private interface Game {

        /** Writes down every step before it checks it. */
        void play(TestBench p, Random random, List<String> history);
    }

    private void playAll(Game game) {
        Random[] random = new Random[GAMES];
        TestBench[] benches = new TestBench[GAMES];
        for (int i = 0; i < GAMES; i++) {
            random[i] = new Random(FIRST + i);
            benches[i] = RandomPlayer.setUp(random[i]);
        }
        IntStream.range(0, GAMES)
            .parallel()
            .forEach(i -> playOne(game, FIRST + i, benches[i], random[i]));
        System.out.println(
            clicks + " clicks, " + disagreements + " disagreements, " + barrels + " barrels, " + piles + " piles");
        assertTrue(piles.get() > 100);
        assertTrue(barrels.get() > 100);
    }

    private void playOne(Game game, int number, TestBench p, Random random) {
        List<String> history = new ArrayList<>();
        try {
            game.play(p, random, history);
        } catch (Throwable error) {
            int steps = history.size();
            List<String> last = history.subList(Math.max(0, steps - SHOWN_STEPS), steps);
            throw new AssertionError("game " + number + " after " + steps + " steps, last ones " + last, error);
        }
        clicks.addAndGet(history.size());
        disagreements.addAndGet(p.disagreements);
        if (p.storage == null) return;
        for (CombinedStorage.Part part : p.storage.layout.parts) if (part.bulk) barrels.incrementAndGet();
    }

    private void countPiles(TestBench p) {
        for (int slot = 1; slot < TestBench.INVENTORY; slot++) {
            if (LiquidContainers.isPile(
                p.onServer.getSlot(slot)
                    .getStack()))
                piles.incrementAndGet();
        }
    }

    private void play(TestBench p, Random random, List<String> history) {
        Map<String, Integer> atStart = p.takeInventory();
        p.assertInSync();
        for (int i = 0; i < CLICKS; i++) {
            // Sometimes the player clicks faster than the server answers
            for (int n = 1 + random.nextInt(3); n > 0; n--) {
                history.add(RandomPlayer.click(p, random));
                assertEquals(atStart, p.takeInventory());
            }
            p.tick();
            p.assertInSync();
            countPiles(p);
        }
    }

    private void playSlowly(TestBench p, Random random, List<String> history) {
        Map<String, Integer> atStart = p.takeInventory();
        p.slow = true;
        for (int i = 0; i < CLICKS / 10; i++) {
            for (int n = 1 + random.nextInt(25); n > 0; n--) {
                history.add(clickOrDeliver(p, random));
                assertEquals(atStart, p.takeInventory());
            }
            // The player waits for a moment, then everything has to be right
            history.add("pause");
            for (int n = 0; n < 3; n++) p.tick();
            p.assertInSync();
            assertEquals(atStart, p.takeInventory());
            countPiles(p);
            if (random.nextBoolean()) for (int n = 0; n < 25; n++) p.tick();
        }
    }

    private static String clickOrDeliver(TestBench p, Random random) {
        int what = random.nextInt(6);
        if (what < 3) return RandomPlayer.click(p, random);
        if (what == 3) {
            p.serverTick();
            return "tick";
        }
        if (what == 4) {
            p.arriveOnServer(1 + random.nextInt(5));
            return "on the server";
        }
        p.arriveOnClient(1 + random.nextInt(5));
        return "on the client";
    }
}
