package com.snellefiets.daywaterflows.pipe;

/**
 * How many steps have flowed in the last cycles. Measured over a single cycle, the display would change all the time
 * with thin pipes.
 */
final class Throughput {

    static final int CYCLES = 4;

    private final int[] steps = new int[CYCLES];
    private int index;

    /** Once per cycle, even if nothing has flowed. */
    void add(int moved) {
        steps[index] = moved;
        index = (index + 1) % CYCLES;
    }

    int sum() {
        int sum = 0;
        for (int moved : steps) {
            sum += moved;
        }
        return sum;
    }

    /** The average of the last cycles. */
    int litersPerSecond(IPipeSettings settings) {
        return sum() * settings.litersPerSecond() / CYCLES;
    }
}
