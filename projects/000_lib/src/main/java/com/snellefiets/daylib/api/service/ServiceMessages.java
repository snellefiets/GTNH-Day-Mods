package com.snellefiets.daylib.api.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

/** What a game and a service on the same PC say to each other: one JSON object per line. */
public final class ServiceMessages {

    /** In bytes. Whoever sends more is cut off. */
    public static final int LONGEST_LINE = 256 * 1024;
    /** Longest name or text from the world within a message. */
    public static final int LONGEST_TEXT = 100;

    private static final Gson GSON = new GsonBuilder().serializeNulls()
        .disableHtmlEscaping()
        .create();

    private ServiceMessages() {}

    /** Something on the line that is not a message. */
    public static final class Broken extends IOException {

        private static final long serialVersionUID = 1L;

        Broken(String why) {
            super(why);
        }
    }

    /** Names and values in turn, in this order. */
    public static Map<String, Object> of(Object... namesAndValues) {
        Map<String, Object> message = new LinkedHashMap<>();
        for (int i = 0; i < namesAndValues.length; i += 2)
            message.put((String) namesAndValues[i], namesAndValues[i + 1]);
        return message;
    }

    /** As text, to compare or to log it. */
    public static String json(Object value) {
        return GSON.toJson(value);
    }

    public static byte[] write(Map<String, ?> message) {
        return (json(message) + "\n").getBytes(StandardCharsets.UTF_8);
    }

    /** Every number comes back as a double. */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> read(byte[] line) throws Broken {
        Object message;
        try {
            message = GSON.fromJson(new String(line, StandardCharsets.UTF_8), Object.class);
        } catch (JsonParseException | StackOverflowError error) {
            throw new Broken("not JSON");
        }
        if (!(message instanceof Map) || !(((Map<?, ?>) message).get("type") instanceof String))
            throw new Broken("not an object with a type");
        return (Map<String, Object>) message;
    }

    /** @throws IllegalArgumentException if there is no text of that name */
    public static String text(Map<String, ?> message, String name) {
        if (message.get(name) instanceof String text) return text;
        throw new IllegalArgumentException(name + " is not a text");
    }

    /** @throws IllegalArgumentException if there is no whole number of that name */
    public static long whole(Map<String, ?> message, String name) {
        if (message.get(name) instanceof Number number && number.doubleValue() == Math.rint(number.doubleValue())
            && Math.abs(number.doubleValue()) < 1L << 53) return number.longValue();
        throw new IllegalArgumentException(name + " is not a whole number");
    }

    /** @throws IllegalArgumentException if there is no object of that name */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> table(Map<String, ?> message, String name) {
        if (message.get(name) instanceof Map) return (Map<String, Object>) message.get(name);
        throw new IllegalArgumentException(name + " is not an object");
    }

    /** Without colours and control characters, and not too long. */
    public static String clean(String text) {
        return clean(text, LONGEST_TEXT);
    }

    public static String clean(String text, int longest) {
        if (text == null) return "";
        String clean = text.replaceAll("§.?", "")
            .replaceAll("[\\p{C}\\p{Z}]+", " ")
            .trim();
        if (clean.length() <= longest) return clean;
        // Never half a character
        return clean.substring(0, Character.isHighSurrogate(clean.charAt(longest - 1)) ? longest - 1 : longest);
    }
}
