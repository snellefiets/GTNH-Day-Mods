package com.snellefiets.daylib.tickday;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.ITickDayTask;
import com.snellefiets.daylib.api.ITickDayWork;
import com.snellefiets.daylib.api.TickDay;
import com.snellefiets.daylib.api.TickDayStep;

class TickDayRunTest {

    private static final long MILLI = 1_000_000;
    private static final int FOREVER = Integer.MAX_VALUE;

    /** What happened, in order. */
    private final List<String> log = new ArrayList<>();
    private long time = 1000;

    /** Needs 1 ms per step. */
    private class Task implements ITickDayTask, ITickDayWork {

        final String name;
        final int steps;
        /** What it says before it is done. */
        TickDayStep answer = TickDayStep.MORE;
        /** The function with this name fails. */
        String fails = "";
        boolean isSilent;
        private int done;

        Task(String name, int steps) {
            this.name = name;
            this.steps = steps;
        }

        private void maybeFail(String function) {
            if (fails.equals(function)) throw new IllegalStateException("on purpose");
        }

        @Override
        public boolean hasWork(MinecraftServer server) {
            return steps > 0;
        }

        @Override
        public ITickDayWork begin(MinecraftServer server) {
            maybeFail("begin");
            log.add("begin " + name);
            return steps == 0 ? null : this;
        }

        @Override
        public TickDayStep step() {
            maybeFail("step");
            time += MILLI;
            if (++done < steps) return answer;
            log.add("finished " + name);
            return TickDayStep.DONE;
        }

        @Override
        public IChatComponent result() {
            maybeFail("result");
            return isSilent ? null : new ChatComponentText(name);
        }
    }

    private TickDayRun run(Task... tasks) {
        List<TickDayTasks.Entry> entries = new ArrayList<>();
        for (Task task : tasks) entries.add(new TickDayTasks.Entry(task.name, 100, task));
        return new TickDayRun(
            null,
            entries,
            (result, nanos) -> log.add(result.getUnformattedText() + " " + nanos / MILLI + " ms"),
            () -> time);
    }

    /** @return the ticks it took */
    private static int finish(TickDayRun run) {
        TimeAccount account = new TimeAccount();
        int ticks = 0;
        while (!run.isFinished()) {
            account.beginTick(0);
            run.work(account);
            ticks++;
        }
        return ticks;
    }

    @Test
    void oneAfterTheOtherAndEachTellsItsResultFirst() {
        finish(run(new Task("a", 3), new Task("b", 2)));
        assertEquals(Arrays.asList("begin a", "finished a", "a 3 ms", "begin b", "finished b", "b 2 ms"), log);
    }

    @Test
    void workIsSpreadOverManyTicks() {
        assertEquals(500, finish(run(new Task("a", 1000))));
    }

    @Test
    void whoWaitsIsAskedOncePerTick() {
        Task patient = new Task("a", 10);
        patient.answer = TickDayStep.WAIT;
        assertEquals(10, finish(run(patient)));
    }

    @Test
    void whoWaitsForeverIsGivenUpAndTheNextOneBegins() {
        Task stuck = new Task("stuck", FOREVER);
        stuck.answer = TickDayStep.WAIT;
        try (LogWatch errors = new LogWatch()) {
            int ticks = finish(run(stuck, new Task("b", 1)));
            assertEquals(TickDay.LENGTH, ticks, 1);
            assertEquals(1, errors.messages.size());
        }
        assertEquals(Arrays.asList("begin stuck", "begin b", "finished b", "b 1 ms"), log);
    }

    @Test
    void nothingToDoOrToTellMeansNoLine() {
        Task silent = new Task("silent", 1);
        silent.isSilent = true;
        finish(run(new Task("idle", 0), silent));
        assertEquals(Arrays.asList("begin idle", "begin silent", "finished silent"), log);
    }

    @Test
    void aFailureAnywhereDoesNotStopTheOthers() {
        for (String function : Arrays.asList("begin", "step", "result")) {
            log.clear();
            Task broken = new Task("broken", 3);
            broken.fails = function;
            try (LogWatch errors = new LogWatch()) {
                finish(run(broken, new Task("b", 1)));
                assertEquals(1, errors.messages.size(), function);
            }
            assertTrue(log.contains("b 1 ms"), function);
            assertFalse(
                log.toString()
                    .contains("broken 3 ms"),
                function);
        }
    }

    @Test
    void longWorkIsReportedOnceAndGoesOn() {
        try (LogWatch warnings = new LogWatch()) {
            finish(run(new Task("slow", 90_000), new Task("b", 1)));
            assertEquals(
                Collections
                    .singletonList("The Tick Day task of slow has been working for 30 seconds and is not finished yet"),
                warnings.messages);
        }
        assertTrue(log.contains("finished slow"));
        assertTrue(log.contains("finished b"));
    }

    @Test
    void severalShortTasksAreNotReported() {
        try (LogWatch warnings = new LogWatch()) {
            finish(run(new Task("a", 20_000), new Task("b", 20_000)));
            assertEquals(Collections.emptyList(), warnings.messages);
        }
    }

    @Test
    void whenTheWorldClosesTheRestIsDoneAtOnce() {
        Task task = new Task("a", 1000);
        TickDayRun run = run(task, new Task("b", 1));
        TimeAccount account = new TimeAccount();
        account.beginTick(0);
        run.work(account);
        run.finishBeforeSaving();
        assertTrue(run.isFinished());
        assertEquals(1000, task.done);
        assertTrue(log.contains("finished b"));
    }

    @Test
    void whenTheWorldClosesNobodyWaits() {
        Task patient = new Task("a", 10);
        patient.answer = TickDayStep.WAIT;
        TickDayRun run = run(patient, new Task("b", 1));
        run.finishBeforeSaving();
        assertTrue(run.isFinished());
        assertEquals(Arrays.asList("begin a", "begin b", "finished b", "b 1 ms"), log);
    }

    @Test
    void theWorldClosesAfterFiveSecondsAtTheLatest() {
        long start = time;
        try (LogWatch warnings = new LogWatch()) {
            TickDayRun run = run(new Task("a", FOREVER), new Task("b", 1));
            run.finishBeforeSaving();
            assertTrue(run.isFinished());
            assertEquals(2, warnings.messages.size());
        }
        assertEquals(TickDayRun.CLOSING_NANOS, time - start);
    }
}
