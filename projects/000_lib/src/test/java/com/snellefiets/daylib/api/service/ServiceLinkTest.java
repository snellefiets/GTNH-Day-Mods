package com.snellefiets.daylib.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** The line against a small service in the test, with short times. */
@Timeout(20)
class ServiceLinkTest {

    private static final ServiceLink.Protocol PROTOCOL = new ServiceLink.Protocol("Test Service", 1, "cancel");
    private static final String WELCOME = "{\"type\":\"welcome\",\"protocol\":1}\n";

    private ServerSocket service;
    private Socket game;
    private BufferedReader fromGame;
    private ServiceLink link;
    private long tick = 1;
    private boolean paused;

    @BeforeEach
    void open() throws IOException {
        service = new ServerSocket(0, 5, InetAddress.getByName("127.0.0.1"));
        ServiceLink.Times times = new ServiceLink.Times();
        times.again = 100;
        times.refused = 700;
        times.greet = 400;
        times.dead = 500;
        times.asleep = 300;
        link = new ServiceLink(PROTOCOL, service.getLocalPort(), times);
        link.start();
    }

    @AfterEach
    void close() throws IOException {
        link.close();
        service.close();
        if (game != null) game.close();
    }

    /** What the server tick does with the line. */
    private void ticks() {
        if (paused) return;
        link.tick(++tick);
        ServiceConnection line = link.connection();
        if (line != null && line.isNew()) line.hello(ServiceMessages.of("type", "hello"));
    }

    private void until(BooleanSupplier what) throws InterruptedException {
        for (long end = System.nanoTime() + 5_000_000_000L; !what.getAsBoolean();) {
            assertTrue(System.nanoTime() < end, "took too long, " + link.state());
            ticks();
            Thread.sleep(5);
        }
    }

    private void accept() throws Exception {
        service.setSoTimeout(5);
        game = null;
        until(() -> {
            try {
                game = service.accept();
            } catch (IOException error) {
                // Not yet
            }
            return game != null;
        });
        fromGame = new BufferedReader(new InputStreamReader(game.getInputStream(), StandardCharsets.UTF_8));
    }

    private void say(String line) throws IOException {
        game.getOutputStream()
            .write(line.getBytes(StandardCharsets.UTF_8));
    }

    private ServiceConnection connect() throws Exception {
        accept();
        until(
            () -> link.connection() != null && !link.connection()
                .isNew());
        assertEquals("{\"type\":\"hello\"}", fromGame.readLine());
        say(WELCOME);
        until(() -> link.state() == ServiceLink.State.CONNECTED);
        return link.connection();
    }

    @Test
    void connectsAndPassesOnInBothDirections() throws Exception {
        ServiceConnection line = connect();
        assertTrue(line.isOpen());
        line.send(ServiceMessages.of("type", "event", "n", 1), false);
        line.send(ServiceMessages.of("type", "event", "n", 2), false);
        assertEquals("{\"type\":\"event\",\"n\":1}", fromGame.readLine());
        assertEquals("{\"type\":\"event\",\"n\":2}", fromGame.readLine());
        say("{\"type\":\"something_new\"}\n{\"type\":\"cancel\",\"why\":\"test\"}\n");
        Map<String, ?>[] got = new Map[1];
        until(() -> (got[0] = line.next()) != null);
        assertEquals("cancel", got[0].get("type"));
        assertNull(line.next());
    }

    @Test
    void comesBackAfterABreakAndBringsNothingOldAlong() throws Exception {
        ServiceConnection first = connect();
        say("{\"type\":\"cancel\",\"why\":\"old\"}\n");
        game.close();
        until(() -> link.connection() != first);
        ServiceConnection second = connect();
        assertNotSame(first, second);
        assertNull(second.next());
        // Whoever still holds the old one does no harm
        first.send(ServiceMessages.of("type", "event"), false);
    }

    @Test
    void answersThePingEvenWhilePaused() throws Exception {
        ServiceConnection line = connect();
        paused = true;
        for (int i = 0; i < 6; i++) {
            Thread.sleep(200);
            say("{\"type\":\"ping\"}\n");
            assertEquals("{\"type\":\"pong\",\"tick\":" + tick + "}", fromGame.readLine());
        }
        assertSame(line, link.connection());
    }

    @Test
    void aPausedGameDoesNotKnock() throws Exception {
        connect();
        paused = true;
        Thread.sleep(400);
        game.close();
        service.setSoTimeout(600);
        try {
            service.accept();
            throw new AssertionError("nobody could say hello");
        } catch (IOException expected) {
            paused = false;
        }
        connect();
    }

    @Test
    void aSilentServiceCountsAsGone() throws Exception {
        ServiceConnection line = connect();
        until(() -> link.connection() != line);
        connect();
    }

    @Test
    void nonsenseEndsTheLine() throws Exception {
        for (String nonsense : new String[] { "nonsense\n", "{\"type\":\n", "[[[[\n" }) {
            ServiceConnection line = connect();
            say(nonsense);
            until(() -> link.connection() != line);
        }
        ServiceConnection line = connect();
        // Never a line break
        byte[] much = new byte[ServiceMessages.LONGEST_LINE + 10];
        java.util.Arrays.fill(much, (byte) 'x');
        game.getOutputStream()
            .write(much);
        until(() -> link.connection() != line);
        connect();
    }

    @Test
    void aFloodFitsUpToTheLimitAndThenEndsTheLine() throws Exception {
        ServiceConnection line = connect();
        StringBuilder flood = new StringBuilder();
        for (int i = 0; i < Inbox.MOST; i++) flood.append("{\"type\":\"cancel\",\"why\":\"flood\"}\n");
        say(flood.toString());
        int[] got = { 0 };
        until(() -> {
            while (line.next() != null) got[0]++;
            return got[0] == Inbox.MOST;
        });
        say(flood.toString() + flood);
        until(() -> link.connection() != line);
        connect();
    }

    @Test
    void anotherVersionIsAskedAgainLater() throws Exception {
        accept();
        until(
            () -> link.connection() != null && !link.connection()
                .isNew());
        say("{\"type\":\"refused\",\"why\":\"protocol\",\"protocol\":2}\n");
        until(() -> link.state() == ServiceLink.State.REFUSED);
        assertEquals(2, link.otherVersion());
        long before = System.nanoTime();
        connect();
        assertTrue(System.nanoTime() - before > 500_000_000L);
    }

    @Test
    void anotherProgramOnThePort() throws Exception {
        accept();
        say("HTTP/1.1 400 Bad Request\r\n\r\n");
        until(() -> link.state() == ServiceLink.State.WRONG_PROGRAM);
        // One that says nothing at all
        accept();
        until(() -> link.connection() == null);
        assertEquals(ServiceLink.State.WRONG_PROGRAM, link.state());
        connect();
    }

    @Test
    void whoDoesNotReadIsCutOff() throws Exception {
        ServiceConnection line = connect();
        String text = new String(new char[50_000]).replace('\0', 'x');
        long longest = 0;
        for (int i = 0; i < 3000; i++) {
            long before = System.nanoTime();
            line.send(ServiceMessages.of("type", "event", "text", text), false);
            longest = Math.max(longest, System.nanoTime() - before);
        }
        // The tick never waits for the line
        assertTrue(longest < 500_000_000L, longest / 1e6 + " ms");
        until(() -> link.connection() != line);
    }

    @Test
    void noThreadStaysBehind() throws Exception {
        connect();
        link.close();
        for (int i = 0; i < 300 && !threads().isEmpty(); i++) Thread.sleep(20);
        assertEquals("", threads());
    }

    /** Every thread of ours and where it is. */
    private static String threads() {
        StringBuilder all = new StringBuilder();
        for (Map.Entry<Thread, StackTraceElement[]> one : Thread.getAllStackTraces()
            .entrySet())
            if (one.getKey()
                .getName()
                .startsWith("Test Service"))
                all.append(one.getKey())
                    .append(Arrays.toString(one.getValue()));
        return all.toString();
    }
}
