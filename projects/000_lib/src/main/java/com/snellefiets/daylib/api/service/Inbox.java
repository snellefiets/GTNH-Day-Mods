package com.snellefiets.daylib.api.service;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;

/** What the service wants, until the next server tick has time for it. */
final class Inbox {

    static final int MOST = 1000;

    private final Queue<Map<String, Object>> messages = new ArrayDeque<>();

    /** @return false if there is no room left */
    synchronized boolean add(Map<String, Object> message) {
        return messages.size() < MOST && messages.add(message);
    }

    /** {@code null} if there is nothing. */
    synchronized Map<String, Object> next() {
        return messages.poll();
    }
}
