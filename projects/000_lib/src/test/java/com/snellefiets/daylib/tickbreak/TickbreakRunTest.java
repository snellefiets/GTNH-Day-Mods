package com.snellefiets.daylib.tickbreak;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.ITickbreakTask;
import com.snellefiets.daylib.api.ITickbreakWork;

class TickbreakRunTest {

    private static final int WINDOW = 2000;

    /** What happened, in order. */
    private final List<String> log = new ArrayList<>();
    private long time = 1000;

    /** Needs 10 ms per step. */
    private class Task implements ITickbreakTask {

        final String name;
        final int total;
        /** The function with this name fails. */
        String fails = "";

        Task(String name, int total) {
            this.name = name;
            this.total = total;
        }

        void maybeFail(String function) {
            if (fails.equals(function)) throw new IllegalStateException("on purpose");
        }

        @Override
        public String text() {
            return name;
        }

        @Override
        public String countText() {
            return "%s of %s";
        }

        @Override
        public ResourceLocation image() {
            return new ResourceLocation("test", name);
        }

        @Override
        public boolean hasWork(MinecraftServer server) {
            maybeFail("hasWork");
            return total > 0;
        }

        @Override
        public ITickbreakWork begin(MinecraftServer server) {
            maybeFail("begin");
            log.add("begin " + name);
            return new ITickbreakWork() {

                int done;

                @Override
                public int total() {
                    maybeFail("total");
                    return total;
                }

                @Override
                public int done() {
                    maybeFail("done");
                    return done;
                }

                @Override
                public boolean step() {
                    maybeFail("step");
                    time += 10;
                    if (done < total) done++;
                    if (done == total) log.add("finished " + name);
                    return done == total;
                }
            };
        }
    }

    private class Hold implements TickbreakHold {

        final List<String> shown = new ArrayList<>();
        int ends;

        @Override
        public void begin(TickbreakProgress first) {
            log.add("window " + first.text);
        }

        @Override
        public void show(TickbreakProgress progress) {
            shown.add(progress.text + " " + progress.done + "/" + progress.total);
        }

        @Override
        public void rest(long millis) {
            time += millis;
        }

        @Override
        public void end() {
            ends++;
            log.add("end");
        }
    }

    private final Hold hold = new Hold();

    private void run(TickbreakHold hold, Task... tasks) {
        List<TickbreakTasks.Entry> entries = new ArrayList<>();
        for (Task task : tasks) entries.add(new TickbreakTasks.Entry(task.name, 100, task));
        new TickbreakRun(null, entries, hold, WINDOW, () -> time).run();
    }

    @Test
    void oneAfterTheOtherAndTheWindowStaysLongEnough() {
        run(hold, new Task("a", 3), new Task("b", 2));
        assertEquals(Arrays.asList("window a", "begin a", "finished a", "begin b", "finished b", "end"), log);
        assertEquals(Arrays.asList("a 0/3", "a 1/3", "a 2/3", "a 3/3", "b 0/2", "b 1/2", "b 2/2"), hold.shown);
        assertEquals(1000 + WINDOW, time);
    }

    @Test
    void longWorkIsNotMadeLonger() {
        run(hold, new Task("a", 500));
        assertEquals(1000 + 5000, time);
    }

    @Test
    void aTaskWithoutWorkRunsButIsNotShown() {
        run(hold, new Task("a", 0), new Task("b", 1));
        assertEquals(Arrays.asList("window b", "begin a", "finished a", "begin b", "finished b", "end"), log);
        assertEquals(Arrays.asList("b 0/1", "b 1/1"), hold.shown);
    }

    @Test
    void withoutWindowEverythingRunsWithoutWaiting() {
        run(null, new Task("a", 1), new Task("b", 1));
        assertEquals(Arrays.asList("begin a", "finished a", "begin b", "finished b"), log);
        assertEquals(1000 + 20, time);
    }

    @Test
    void aFailureAnywhereDoesNotStopTheOthers() {
        for (String function : Arrays.asList("hasWork", "begin", "total", "done", "step")) {
            log.clear();
            Task broken = new Task("broken", 3);
            broken.fails = function;
            run(hold, broken, new Task("b", 1));
            assertTrue(log.contains("finished b"), function);
            assertEquals("end", log.get(log.size() - 1), function);
        }
        assertEquals(5, hold.ends);
    }

    @Test
    void longWorkIsReportedOnceAndGoesOn() {
        try (LogWatch warnings = new LogWatch()) {
            run(hold, new Task("slow", 9000), new Task("b", 1));
            assertEquals(
                Arrays.asList(
                    "The Tickbreak task of slow has been working for 30 seconds and is not finished yet, 3000 of 9000 done"),
                warnings.messages);
        }
        assertTrue(log.contains("finished slow"));
        assertTrue(log.contains("finished b"));
    }

    @Test
    void longWorkIsReportedWithoutWindowToo() {
        try (LogWatch warnings = new LogWatch()) {
            run(null, new Task("slow", 9000));
            assertEquals(1, warnings.messages.size());
        }
    }

    @Test
    void severalShortTasksAreNotReported() {
        try (LogWatch warnings = new LogWatch()) {
            run(hold, new Task("a", 2000), new Task("b", 2000));
            assertEquals(new ArrayList<String>(), warnings.messages);
        }
    }

    @Test
    void theGameGoesOnEvenAfterAnError() {
        Task task = new Task("a", 1) {

            @Override
            public ITickbreakWork begin(MinecraftServer server) {
                throw new StackOverflowError();
            }
        };
        assertThrows(StackOverflowError.class, () -> run(hold, task));
        assertEquals(1, hold.ends);
    }
}
