package com.snellefiets.daylib.tickbreak;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.ITickbreakTask;
import com.snellefiets.daylib.api.ITickbreakWork;
import com.snellefiets.daylib.api.Tickbreak;

class TickbreakTasksTest {

    private final List<TickbreakTasks.Entry> list = new ArrayList<>();

    private void add(String modId, int priority, String name) {
        TickbreakTasks.add(list, new TickbreakTasks.Entry(modId, priority, new Named(name)));
    }

    private String order() {
        StringBuilder text = new StringBuilder();
        for (TickbreakTasks.Entry entry : list) {
            text.append(entry.task.text())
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
        add("c", Tickbreak.DEFAULT_PRIORITY, "middle");
        assertEquals("early middle late", order());
    }

    private static final class Named implements ITickbreakTask {

        private final String name;

        Named(String name) {
            this.name = name;
        }

        @Override
        public String text() {
            return name;
        }

        @Override
        public String countText() {
            return "";
        }

        @Override
        public ResourceLocation image() {
            return null;
        }

        @Override
        public boolean hasWork(MinecraftServer server) {
            return false;
        }

        @Override
        public ITickbreakWork begin(MinecraftServer server) {
            return null;
        }
    }
}
