package com.snellefiets.daylib.tickday;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.MinecraftServer;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.ITickDayTask;
import com.snellefiets.daylib.api.ITickDayWork;
import com.snellefiets.daylib.api.TickDay;

class TickDayTasksTest {

    private final List<TickDayTasks.Entry> list = new ArrayList<>();

    private void add(String modId, int priority, String name) {
        TickDayTasks.add(list, new TickDayTasks.Entry(modId, priority, new Named(name)));
    }

    private String order() {
        StringBuilder text = new StringBuilder();
        for (TickDayTasks.Entry entry : list) {
            text.append(((Named) entry.task).name)
                .append(' ');
        }
        return text.toString()
            .trim();
    }

    @Test
    void theLowestNumberComesFirst() {
        add("a", 300, "third");
        add("b", 100, "first");
        add("c", 200, "second");
        assertEquals("first second third", order());
    }

    @Test
    void withTheSameNumberTheModDecides() {
        add("camps", 100, "camps1");
        add("birds", 100, "birds");
        add("camps", 100, "camps2");
        add("ants", 100, "ants");
        assertEquals("ants birds camps1 camps2", order());
    }

    @Test
    void withoutANumberItIsInTheMiddle() {
        add("a", 150, "late");
        add("b", 50, "early");
        add("c", TickDay.DEFAULT_PRIORITY, "middle");
        assertEquals("early middle late", order());
    }

    private static final class Named implements ITickDayTask {

        private final String name;

        Named(String name) {
            this.name = name;
        }

        @Override
        public boolean hasWork(MinecraftServer server) {
            return false;
        }

        @Override
        public ITickDayWork begin(MinecraftServer server) {
            return null;
        }
    }
}
