package com.snellefiets.daylib.api.service;

import java.util.Map;

/** Args that have passed {@link ArgSpec#check}. */
public final class Args {

    private final Map<String, Object> values;

    Args(Map<String, Object> values) {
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
