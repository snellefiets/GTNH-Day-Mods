package com.snellefiets.daylib.api.service;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Map;

import com.snellefiets.daylib.DayLib;

/** One line to a service from the first word to the break. Nothing of it reaches the next one. */
public final class ServiceConnection {

    private final Inbox inbox = new Inbox();
    private final Outbox outbox = new Outbox();
    private final Socket socket;
    private final String service;
    private final Thread writer;
    private volatile boolean welcomed;
    private boolean greeted;

    ServiceConnection(Socket socket, String service, int number) {
        this.socket = socket;
        this.service = service;
        writer = new Thread(this::write, service + " writer " + number);
        writer.setDaemon(true);
    }

    void start() {
        writer.start();
    }

    void welcome() {
        welcomed = true;
    }

    void receive(Map<String, Object> message) throws IOException {
        if (!inbox.add(message)) throw new IOException("too many messages at once");
    }

    /** Nobody has said hello yet. */
    public boolean isNew() {
        return !greeted;
    }

    public void hello(Map<String, ?> hello) {
        greeted = true;
        send(hello);
    }

    /** The service has answered, now everything may be sent. */
    public boolean isOpen() {
        return welcomed;
    }

    /** The next thing that the service wants, {@code null} if there is nothing. */
    public Map<String, Object> next() {
        return inbox.next();
    }

    public void send(Map<String, ?> message) {
        send(message, false);
    }

    /** A newer one always follows, so it may get lost if the line is slow. */
    public void sendState(Map<String, ?> message) {
        send(message, true);
    }

    private void send(Map<String, ?> message, boolean isState) {
        byte[] line = ServiceMessages.write(message);
        if (line.length > ServiceMessages.LONGEST_LINE) {
            DayLib.LOG.warn("Not sent to the {}, too long: {}", service, message.get("type"));
            return;
        }
        if (outbox.add(line, isState)) return;
        DayLib.LOG.warn("The {} does not listen any more", service);
        close();
    }

    private void write() {
        try {
            OutputStream out = socket.getOutputStream();
            for (byte[] line; (line = outbox.take()) != null;) out.write(line);
        } catch (IOException | InterruptedException error) {
            // The reader notices it too and starts again
        } finally {
            close();
        }
    }

    void close() {
        outbox.close();
        try {
            socket.close();
        } catch (IOException error) {
            // Closed is closed
        }
    }
}
