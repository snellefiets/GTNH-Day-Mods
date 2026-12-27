package com.snellefiets.daylib.api;

/** How much of which liquid is in a place or was taken from it. Immutable. */
public final class LiquidAmount {

    /** No liquid. */
    public static final LiquidAmount EMPTY = new LiquidAmount(null, 0);

    private final String name;
    private final int steps;

    private LiquidAmount(String name, int steps) {
        this.name = name;
        this.steps = steps;
    }

    /** Gives {@link #EMPTY} for 0 or fewer steps. */
    public static LiquidAmount of(String name, int steps) {
        return name == null || steps <= 0 ? EMPTY : new LiquidAmount(name, steps);
    }

    /** The name Forge uses, for example "water". {@code null} if there is nothing. */
    public String name() {
        return name;
    }

    /** 0 to 8. */
    public int steps() {
        return steps;
    }

    /** The same amount in L. */
    public int liters() {
        return steps * WorldLiquid.LITERS_PER_STEP;
    }

    public boolean isEmpty() {
        return steps == 0;
    }

    @Override
    public String toString() {
        return isEmpty() ? "empty" : steps + "/" + WorldLiquid.STEPS_PER_BLOCK + " " + name;
    }
}
