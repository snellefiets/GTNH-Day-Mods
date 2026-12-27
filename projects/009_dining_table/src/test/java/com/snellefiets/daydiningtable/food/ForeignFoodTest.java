package com.snellefiets.daydiningtable.food;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daydiningtable.DayDiningTable;
import com.snellefiets.daydiningtable.GameStandIn;

class ForeignFoodTest {

    private static final Logger LOG = (Logger) DayDiningTable.LOG;

    private final LogReader log = new LogReader();

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    @BeforeEach
    void listen() {
        log.start();
        LOG.addAppender(log);
    }

    @AfterEach
    void stopListening() {
        LOG.removeAppender(log);
    }

    @Test
    void theAnswerOfWorkingFoodCounts() {
        assertEquals(4, ForeignFood.ask(new ItemStack(Items.apple), 0, () -> 4));
        assertEquals(0, log.messages.size());
    }

    @Test
    void failingFoodGivesTheOtherAnswerAndIsReportedOnce() {
        ItemStack bread = new ItemStack(Items.bread);
        for (int i = 0; i < 3; i++) {
            assertEquals(7, ForeignFood.<Integer>ask(bread, 7, () -> { throw new IllegalStateException("rotten"); }));
        }
        assertEquals(1, log.messages.size());
        assertEquals("The food minecraft:bread failed at the dining table", log.messages.get(0));
    }

    /** That is what a mod built for another version of the pack throws. */
    @Test
    void missingClassesCountAsFailureToo() {
        ItemStack cookie = new ItemStack(Items.cookie);
        assertEquals(1, ForeignFood.<Integer>ask(cookie, 1, () -> { throw new NoClassDefFoundError("old/Api"); }));
    }

    private static final class LogReader extends AbstractAppender {

        final List<String> messages = new ArrayList<>();

        LogReader() {
            super("reader", null, null);
        }

        @Override
        public void append(LogEvent event) {
            messages.add(
                event.getMessage()
                    .getFormattedMessage());
        }
    }
}
