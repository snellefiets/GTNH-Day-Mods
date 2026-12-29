package com.snellefiets.daylib.api.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ServiceMessagesTest {

    private static Map<String, Object> read(String line) throws ServiceMessages.Broken {
        return ServiceMessages.read(line.getBytes(StandardCharsets.UTF_8));
    }

    private static String write(Object... namesAndValues) {
        return new String(ServiceMessages.write(ServiceMessages.of(namesAndValues)), StandardCharsets.UTF_8);
    }

    @Test
    void readsAPlanAsAServiceSendsIt() throws Exception {
        Map<String, Object> plan = read(
            "{\"type\":\"plan\",\"agent\":\"a\",\"plan\":7,\"situation\":12,\"goal\":\"Look\",\"steps\":"
                + "[{\"skill\":\"go_to\",\"args\":{\"x\":12,\"y\":64.0,\"z\":-3}}]}");
        assertEquals(7, ServiceMessages.whole(plan, "plan"));
        assertEquals("Look", ServiceMessages.text(plan, "goal"));
        @SuppressWarnings("unchecked")
        Map<String, Object> step = ((List<Map<String, Object>>) plan.get("steps")).get(0);
        // Every number arrives as a double and has to fit all the same
        assertEquals(
            "{x=12, y=64, z=-3}",
            new ArgSpec().position()
                .check(ServiceMessages.table(step, "args"))
                .toString());
    }

    @Test
    void refusesWhatIsNoMessage() {
        for (String line : Arrays
            .asList("", "null", "[]", "7", "hello", "{\"type\":5}", "{}", "HTTP/1.1 400 Bad", "{\"type\":"))
            assertThrows(ServiceMessages.Broken.class, () -> read(line), line);
        char[] deep = new char[ServiceMessages.LONGEST_LINE];
        Arrays.fill(deep, '[');
        assertThrows(ServiceMessages.Broken.class, () -> read(new String(deep)));
    }

    @Test
    void missingOrWrongFieldsAreTold() throws Exception {
        Map<String, Object> message = read("{\"type\":\"query\",\"id\":1.5,\"name\":7,\"args\":[]}");
        assertThrows(IllegalArgumentException.class, () -> ServiceMessages.whole(message, "id"));
        assertThrows(IllegalArgumentException.class, () -> ServiceMessages.whole(message, "nothing"));
        assertThrows(IllegalArgumentException.class, () -> ServiceMessages.text(message, "name"));
        assertThrows(IllegalArgumentException.class, () -> ServiceMessages.table(message, "args"));
    }

    @Test
    void writesOneLineWithWholeNumbers() {
        assertEquals(
            "{\"type\":\"event\",\"position\":[1,2,-3],\"result\":null,\"text\":\"a\\nb <ü>\"}\n",
            write("type", "event", "position", new int[] { 1, 2, -3 }, "result", null, "text", "a\nb <ü>"));
        assertEquals("{\"id\":123456789012}\n", write("id", 123456789012L));
    }

    @Test
    void cleansTextFromTheWorld() {
        assertEquals("Red name", ServiceMessages.clean(" §cRed\n\tname\u0000 "));
        assertEquals("", ServiceMessages.clean(null));
        assertEquals(
            100,
            ServiceMessages.clean(new String(new char[300]).replace('\0', 'x'))
                .length());
        // Never half an emoji at the end
        assertEquals("ab", ServiceMessages.clean("ab\uD83D\uDE00", 3));
    }

    @Test
    void aFullOutboxDropsTheStateFirst() throws Exception {
        Outbox outbox = new Outbox();
        byte[] event = { 1 };
        byte[] state = { 2 };
        for (int i = 0; i < Outbox.MOST / 2; i++) {
            assertTrue(outbox.add(event, false));
            assertTrue(outbox.add(state, true));
        }
        for (int i = 0; i < Outbox.MOST / 2; i++) assertTrue(outbox.add(event, false));
        assertFalse(outbox.add(event, false));
        for (int i = 0; i < Outbox.MOST; i++) assertArrayEquals(event, outbox.take());
        outbox.close();
        assertNull(outbox.take());
    }
}
