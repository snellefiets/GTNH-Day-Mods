package com.snellefiets.daylib.api.control;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.entity.Entity;

/** How one thing looks to others right now: what it is, where it is and what there is to know about it. */
public final class Sight {

    /** Its name for commands and events. It keeps it for as long as it exists. */
    public final String thing;
    public final String kind;
    public final int dimension;
    public final double x;
    public final double y;
    public final double z;
    public final Map<String, Object> state = new LinkedHashMap<>();

    public Sight(String thing, String kind, Entity entity) {
        this(thing, kind, entity.dimension, entity.posX, entity.posY, entity.posZ);
    }

    public Sight(String thing, String kind, int dimension, double x, double y, double z) {
        this.thing = thing;
        this.kind = kind;
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /** @param value a text, a number, a yes or no, a list of them, or {@code null} to leave it out */
    public Sight with(String name, Object value) {
        if (value != null) state.put(name, value);
        return this;
    }

    /** A name that stays the same after the entity was saved and loaded again. */
    public static String nameOf(String kind, Entity entity) {
        return kind + "-"
            + entity.getUniqueID()
                .toString()
                .substring(0, 6);
    }
}
