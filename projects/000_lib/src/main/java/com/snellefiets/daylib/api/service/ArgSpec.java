package com.snellefiets.daylib.api.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Which args a command takes. Checks them, and describes them as a JSON schema for whoever gives the commands. */
public final class ArgSpec {

    /** One value: what it may be, and how that is said in a JSON schema. */
    private interface Arg {

        /** @throws IllegalArgumentException with the reason, without the name */
        Object check(Object value);

        Map<String, Object> schema();
    }

    private final Map<String, Arg> args = new LinkedHashMap<>();
    /** One of these groups has to be there, complete, and nothing of the others. */
    private final List<List<String>> choices = new ArrayList<>();
    private final Set<String> optional = new LinkedHashSet<>();

    public ArgSpec whole(String name) {
        return whole(name, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public ArgSpec whole(String name, int min, int max) {
        return whole(name, min, max, null);
    }

    /** @param description {@code null} if the name says it all */
    public ArgSpec whole(String name, int min, int max, String description) {
        args.put(name, new Whole(min, max, description));
        return this;
    }

    public ArgSpec text(String name, int longest, String description) {
        args.put(name, new Text(longest, description));
        return this;
    }

    /** One of these words. */
    public ArgSpec word(String name, String description, String... words) {
        args.put(name, new Word(Arrays.asList(words), description));
        return this;
    }

    public ArgSpec position() {
        return whole("x").whole("y")
            .whole("z");
    }

    public ArgSpec optional(String name) {
        optional.add(name);
        return this;
    }

    public ArgSpec oneOf(String... names) {
        choices.add(Arrays.asList(names));
        return this;
    }

    /** @throws IllegalArgumentException with the reason if something is missing, unknown or out of range */
    public Args check(Map<String, ?> raw) {
        Map<String, Object> checked = new LinkedHashMap<>();
        for (Map.Entry<String, ?> entry : raw.entrySet()) {
            Arg arg = args.get(entry.getKey());
            if (arg == null) throw new IllegalArgumentException("unknown: " + entry.getKey());
            try {
                checked.put(entry.getKey(), arg.check(entry.getValue()));
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException(entry.getKey() + " " + error.getMessage());
            }
        }
        checkComplete(checked.keySet());
        return new Args(checked);
    }

    private void checkComplete(Set<String> given) {
        if (choices.isEmpty()) {
            for (String name : args.keySet()) {
                if (!optional.contains(name) && !given.contains(name))
                    throw new IllegalArgumentException("missing: " + name);
            }
            return;
        }
        for (List<String> choice : choices) if (given.equals(new LinkedHashSet<>(choice))) return;
        throw new IllegalArgumentException("needs one of " + choices);
    }

    public Map<String, Object> schema() {
        Map<String, Object> properties = new LinkedHashMap<>();
        args.forEach((name, arg) -> properties.put(name, arg.schema()));
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("additionalProperties", false);
        schema.put("properties", properties);
        if (choices.isEmpty()) {
            Collection<String> required = new ArrayList<>(args.keySet());
            required.removeAll(optional);
            if (!required.isEmpty()) schema.put("required", required);
        } else {
            List<Object> oneOf = new ArrayList<>();
            for (List<String> choice : choices) oneOf.add(Collections.singletonMap("required", choice));
            schema.put("oneOf", oneOf);
        }
        return schema;
    }

    private static Map<String, Object> schemaOf(String type, String description) {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", type);
        if (description != null) schema.put("description", description);
        return schema;
    }

    private static final class Whole implements Arg {

        final int min;
        final int max;
        final String description;

        Whole(int min, int max, String description) {
            this.min = min;
            this.max = max;
            this.description = description;
        }

        @Override
        public Object check(Object value) {
            // JSON readers return every number as a double
            if (!(value instanceof Number number) || number.doubleValue() != Math.rint(number.doubleValue()))
                throw new IllegalArgumentException("is not a whole number");
            if (number.doubleValue() < min || number.doubleValue() > max)
                throw new IllegalArgumentException("is out of range, from " + min + " to " + max);
            return number.intValue();
        }

        @Override
        public Map<String, Object> schema() {
            Map<String, Object> schema = schemaOf("integer", description);
            if (min == Integer.MIN_VALUE) return schema;
            schema.put("minimum", min);
            schema.put("maximum", max);
            return schema;
        }
    }

    private static final class Text implements Arg {

        final int longest;
        final String description;

        Text(int longest, String description) {
            this.longest = longest;
            this.description = description;
        }

        @Override
        public Object check(Object value) {
            if (!(value instanceof String text)) throw new IllegalArgumentException("is not a text");
            if (text.isEmpty() || text.length() > longest)
                throw new IllegalArgumentException("has the wrong length, from 1 to " + longest);
            return text;
        }

        @Override
        public Map<String, Object> schema() {
            Map<String, Object> schema = schemaOf("string", description);
            schema.put("minLength", 1);
            schema.put("maxLength", longest);
            return schema;
        }
    }

    private static final class Word implements Arg {

        final List<String> words;
        final String description;

        Word(List<String> words, String description) {
            this.words = words;
            this.description = description;
        }

        @Override
        public Object check(Object value) {
            if (!words.contains(value)) throw new IllegalArgumentException("is none of " + words);
            return value;
        }

        @Override
        public Map<String, Object> schema() {
            Map<String, Object> schema = schemaOf("string", description);
            schema.put("enum", words);
            return schema;
        }
    }
}
