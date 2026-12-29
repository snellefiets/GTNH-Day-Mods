package com.snellefiets.daylib.api.service;

import java.util.Map;

/** The values for one command, see {@link ArgSpec#check}. */
public final class Args {

    private final Map<String, Object> values;

    /** For somebody who gives a command from within the code. Whole numbers have to be of the type Integer. */
    public Args(Map<String, Object> values) {
        this.values = values;
    }

    public boolean has(String name) {
        return values.containsKey(name);
    }

    public int whole(String name) {
        return (Integer) values.get(name);
    }

    public String text(String name) {
        return (String) values.get(name);
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
