package com.snellefiets.daylib.api.service;

import java.util.ArrayDeque;
import java.util.Deque;

/** What waits to be sent. If the line is slow, news about the state are dropped first, a newer one always follows. */
final class Outbox {

    static final int MOST = 1000;

    private static final class Line {

        final byte[] bytes;
        final boolean state;

        Line(byte[] bytes, boolean state) {
            this.bytes = bytes;
            this.state = state;
        }
    }

    private final Deque<Line> lines = new ArrayDeque<>();
    private boolean closed;

    /** @return false if there is no room left, not even without the news about the state */
    synchronized boolean add(byte[] bytes, boolean state) {
        if (closed) return true;
        if (lines.size() >= MOST) lines.removeIf(line -> line.state);
        if (lines.size() >= MOST) return false;
        lines.add(new Line(bytes, state));
        notifyAll();
        return true;
    }

    /** Waits for the next line. {@code null} after {@link #close}. */
    synchronized byte[] take() throws InterruptedException {
        while (lines.isEmpty() && !closed) wait();
        return closed ? null : lines.remove().bytes;
    }

    synchronized void close() {
        closed = true;
        lines.clear();
        notifyAll();
    }
}
