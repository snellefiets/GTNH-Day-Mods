package com.snellefiets.daylib.api.service;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.snellefiets.daylib.DayLib;

/**
 * The line to a service on this PC. It looks for it in the background, comes back after a break and never lets the game
 * wait. Knows nothing about Minecraft: the server tick only puts messages in and takes them out.
 */
public final class ServiceLink {

    public enum State {
        /** Nobody answers on the port. */
        SEARCHING,
        CONNECTED,
        /** The service speaks another version. */
        REFUSED,
        /** Some other program uses the port. */
        WRONG_PROGRAM
    }

    /** What both sides have agreed on. */
    public static final class Protocol {

        /** For the log. */
        final String service;
        final int version;
        final Set<String> wishes;

        /** @param wishes the types of messages that wait for the server tick. All others are ignored */
        public Protocol(String service, int version, String... wishes) {
            this.service = service;
            this.version = version;
            this.wishes = new HashSet<>(Arrays.asList(wishes));
        }
    }

    /** All in milliseconds. */
    static final class Times {

        int again = 5000;
        int refused = 60_000;
        int greet = 10_000;
        /** The service asks every 15 seconds whether anybody is there. */
        int dead = 45_000;
        int connect = 1000;
        /** Without a server tick for so long the game is paused, and nobody could say hello. */
        int asleep = 2000;
    }

    private final Protocol protocol;
    private final int port;
    private final Times times;
    private final Thread thread;

    private volatile boolean closed;
    private volatile State state = State.SEARCHING;
    private volatile long otherVersion;
    private volatile long tick;
    private volatile long lastTick = System.nanoTime();
    private volatile ServiceConnection connection;
    private int sessions;

    public ServiceLink(Protocol protocol, int port) {
        this(protocol, port, new Times());
    }

    ServiceLink(Protocol protocol, int port, Times times) {
        this.protocol = protocol;
        this.port = port;
        this.times = times;
        thread = new Thread(this::run, protocol.service + " reader");
        thread.setDaemon(true);
    }

    public void start() {
        thread.start();
    }

    /** For good. Everything that is not sent yet is lost. */
    public void close() {
        closed = true;
        ServiceConnection open = connection;
        if (open != null) open.close();
        thread.interrupt();
    }

    public int port() {
        return port;
    }

    public State state() {
        return state;
    }

    /** The version of a service that has refused. */
    public long otherVersion() {
        return otherVersion;
    }

    // Called in the server tick ----------------------------------------------------------------

    /** Once per tick, with the counter of the game. */
    public void tick(long now) {
        tick = now;
        lastTick = System.nanoTime();
    }

    /** The open line, {@code null} if there is none. Another one after every break. */
    public ServiceConnection connection() {
        return connection;
    }

    // In the background ------------------------------------------------------------------------

    private void run() {
        while (!closed) {
            try {
                Thread.sleep(asleep() ? 200 : talk());
            } catch (InterruptedException error) {
                // close() wakes it up
            } catch (RuntimeException error) {
                DayLib.LOG.error("The line to the {} failed, trying again", protocol.service, error);
            }
        }
    }

    private boolean asleep() {
        return System.nanoTime() - lastTick > times.asleep * 1_000_000L;
    }

    /** One connection from start to end. @return the milliseconds until the next try */
    private int talk() {
        ServiceConnection mine = null;
        try (Socket socket = new Socket(Proxy.NO_PROXY)) {
            socket.connect(
                new InetSocketAddress(InetAddress.getByAddress(new byte[] { 127, 0, 0, 1 }), port),
                times.connect);
            socket.setTcpNoDelay(true);
            socket.setSoTimeout(times.greet);
            mine = new ServiceConnection(socket, protocol.service, ++sessions);
            if (closed) return 0;
            mine.start();
            connection = mine;
            return listen(mine, socket) ? times.again : times.refused;
        } catch (ServiceMessages.Broken | IllegalArgumentException | SocketTimeoutException error) {
            misunderstood(mine, error);
        } catch (IOException error) {
            if (mine == null || !mine.isOpen()) state = State.SEARCHING;
            else if (!closed) DayLib.LOG.info("The {} is gone: {}", protocol.service, error.getMessage());
        } finally {
            connection = null;
            if (mine != null) {
                mine.close();
                if (mine.isOpen()) state = State.SEARCHING;
            }
        }
        return times.again;
    }

    /** A program that does not listen at all ends up here as well, with a timeout while connecting. */
    private void misunderstood(ServiceConnection mine, Exception error) {
        if (mine == null) state = State.SEARCHING;
        else if (mine.isOpen()) DayLib.LOG.warn("The {} is gone: {}", protocol.service, error.getMessage());
        else if (!closed) state = State.WRONG_PROGRAM;
    }

    /** Until the other side hangs up. @return false if it speaks another version */
    private boolean listen(ServiceConnection mine, Socket socket) throws IOException {
        InputStream in = new BufferedInputStream(socket.getInputStream(), 8192);
        for (byte[] line; (line = readLine(in)) != null;) {
            Map<String, Object> message = ServiceMessages.read(line);
            String type = (String) message.get("type");
            if (type.equals("welcome")) {
                socket.setSoTimeout(times.dead);
                state = State.CONNECTED;
                mine.welcome();
                DayLib.LOG.info("Connected to the {} on port {}", protocol.service, port);
            } else if (type.equals("refused")) {
                refused(ServiceMessages.whole(message, "protocol"));
                return false;
            } else if (type.equals("ping")) {
                // From here, so that the line stays alive while the game is paused
                mine.send(ServiceMessages.of("type", "pong", "tick", tick), false);
            } else if (protocol.wishes.contains(type)) {
                mine.receive(message);
            }
        }
        if (!mine.isOpen()) state = State.SEARCHING;
        return true;
    }

    private void refused(long version) {
        otherVersion = version;
        state = State.REFUSED;
        DayLib.LOG.warn("The {} speaks version {}, this mod version {}", protocol.service, version, protocol.version);
    }

    /** {@code null} at the end. */
    private static byte[] readLine(InputStream in) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream(256);
        for (int one; (one = in.read()) != '\n';) {
            if (one < 0) return null;
            if (line.size() >= ServiceMessages.LONGEST_LINE) throw new ServiceMessages.Broken("line too long");
            line.write(one);
        }
        return line.toByteArray();
    }
}
