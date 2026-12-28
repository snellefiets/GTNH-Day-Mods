package com.snellefiets.daylib.api;

import com.snellefiets.daylib.thread.ServerTasks;

/**
 * Messages from the clients arrive in a thread of their own, but the world may only be read and changed in the one of
 * the server.
 */
public final class ServerThread {

    private ServerThread() {}

    /** Runs the task at the end of this server tick. Can be called from every thread. */
    public static void run(Runnable task) {
        ServerTasks.add(task);
    }
}
