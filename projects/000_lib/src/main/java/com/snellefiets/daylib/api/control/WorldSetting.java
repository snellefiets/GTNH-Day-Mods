package com.snellefiets.daylib.api.control;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

/** A number that can be changed while the game runs. It is not saved: after a restart everything is as before. */
public final class WorldSetting {

    public final String name;
    /** What changes with it, and in which unit. */
    public final String about;
    public final double min;
    public final double max;
    /** As it is without anybody steering. */
    public final double usual;
    private final DoubleSupplier value;
    private final DoubleConsumer change;

    public WorldSetting(String name, String about, double min, double max, DoubleSupplier value,
        DoubleConsumer change) {
        this.name = name;
        this.about = about;
        this.min = min;
        this.max = max;
        this.value = value;
        this.change = change;
        usual = value.getAsDouble();
    }

    public double value() {
        return value.getAsDouble();
    }

    /** @throws IllegalArgumentException if it is out of range */
    public void set(double to) {
        if (!(to >= min && to <= max))
            throw new IllegalArgumentException(name + " is out of range, from " + min + " to " + max);
        change.accept(to);
    }

    public void reset() {
        change.accept(usual);
    }
}
