package com.snellefiets.daywaterflows.sealing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.ChunkData;

class SealingOrdersTest {

    private final SealingOrders orders = new SealingOrders();
    private final List<String> heard = new ArrayList<>();

    /** Two of the same name are the same player. */
    private class Player implements SealingListener {

        private final String name;

        Player(String name) {
            this.name = name;
        }

        @Override
        public void sealed(SealingResult result) {
            heard.add(name + (result.isSecondLook ? " again " : " ") + result.blocks);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Player player && player.name.equals(name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    private void order(String... names) {
        for (String name : names) {
            orders.answerTo(new Player(name));
        }
    }

    private List<String> finish(int blocks) {
        heard.clear();
        orders.counter()
            .addBlocks(blocks);
        orders.finish();
        return heard;
    }

    private List<String> finishSecondLook(int blocks) {
        orders.beginSecondLook();
        return finish(blocks);
    }

    @Test
    void everyoneWhoOrderedHearsItOnce() {
        order("Ann", "Ben", "Ann");
        assertEquals(Arrays.asList("Ben 3", "Ann 3"), finish(3));
        assertEquals(Arrays.asList(), finish(3));
    }

    /** They have logged in again in the meantime. The old connection does not reach them anymore. */
    @Test
    void theNewestOfTwoEqualOnesHearsIt() {
        List<String> reached = new ArrayList<>();
        orders.answerTo(new Player("Ann"));
        orders.answerTo(new Player("Ann") {

            @Override
            public void sealed(SealingResult result) {
                reached.add("new");
            }
        });
        assertEquals(Arrays.asList(), finish(0));
        assertEquals(Arrays.asList("new"), reached);
    }

    @Test
    void theSecondLookOnlySpeaksUpIfItHasFoundSomething() {
        order("Ann");
        finish(3);
        assertEquals(Arrays.asList("Ann again 2"), finishSecondLook(2));
        assertEquals(Arrays.asList(), finishSecondLook(0));
        // Nothing more has run out, so that was the last one
        assertEquals(Arrays.asList(), finishSecondLook(2));
    }

    @Test
    void anotherOrderInBetweenDoesNotEndTheWaiting() {
        order("Ann");
        finish(3);
        order("Ben");
        assertEquals(Arrays.asList("Ben 0"), finish(0));
        assertEquals(Arrays.asList("Ann again 2"), finishSecondLook(2));
    }

    @Test
    void anOrderDuringTheSecondLookIsAnsweredTogetherWithIt() {
        order("Ann", "Ben");
        finish(3);
        orders.beginSecondLook();
        order("Ben");
        assertEquals(Arrays.asList("Ann again 2", "Ben 2"), finish(2));
        assertEquals(Arrays.asList("Ann again 1", "Ben again 1"), finishSecondLook(1));
    }

    /** Neither has a turn later on, whatever happens around them. */
    @Test
    void whatIsLeftAtTheEndIsNotWantedAnymore() {
        ChunkData ordered = new ChunkData();
        ChunkData belowALeak = new ChunkData();
        orders.want(ordered);
        orders.lookAgain(belowALeak);
        assertTrue(orders.isWanted(ordered) && orders.isSecondLook(belowALeak));
        orders.finish();
        assertFalse(orders.isWanted(ordered) || orders.isSecondLook(belowALeak));
    }

    @Test
    void countsWhatIsSkipped() {
        int[] missing = { 0 };
        ChunkData unloaded = new ChunkData();
        ChunkData done = new ChunkData();
        orders.want(unloaded);
        orders.want(done);
        orders.want(new ChunkData());
        orders.skip();
        assertEquals(3, orders.wantedCount());
        orders.unloaded(unloaded);
        orders.unloaded(new ChunkData());
        orders.done(done);
        orders.answerTo(result -> missing[0] = result.missing);
        orders.finish();
        assertEquals(3, missing[0]);
    }

    @Test
    void showsTheFirstOfTheLeaksThatAreTooWide() {
        SealingResult[] answer = { null };
        orders.answerTo(result -> answer[0] = result);
        orders.counter()
            .addTooWide(1, 2, 3);
        orders.counter()
            .addTooWide(4, 5, 6);
        orders.finish();
        assertEquals("2 1 2 3", answer[0].tooWide + " " + answer[0].x + " " + answer[0].y + " " + answer[0].z);
    }
}
