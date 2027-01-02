package com.snellefiets.daycraftingstation.station;

/** Items and blocks for tests that need no station. */
public final class Game {

    private Game() {}

    public static void start() {
        // Its first use starts everything
        new TestBench();
    }
}
