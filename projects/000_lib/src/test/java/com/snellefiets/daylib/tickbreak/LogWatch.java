package com.snellefiets.daylib.tickbreak;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;

import com.snellefiets.daylib.DayLib;

/** Collects what the mod writes into its log until it is closed. */
final class LogWatch extends AbstractAppender implements AutoCloseable {

    final List<String> messages = new ArrayList<>();

    LogWatch() {
        super("LogWatch", null, null);
        start();
        ((Logger) DayLib.LOG).addAppender(this);
    }

    @Override
    public void append(LogEvent event) {
        messages.add(
            event.getMessage()
                .getFormattedMessage());
    }

    @Override
    public void close() {
        ((Logger) DayLib.LOG).removeAppender(this);
        stop();
    }
}
