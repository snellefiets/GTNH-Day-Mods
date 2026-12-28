package com.snellefiets.daywaterflows.leveling;

/**
 * How much the runners near the players may do. As many columns per player as are set, no matter how many of their
 * chunks overlap. What is left over when dividing counts the next time.
 */
final class RunnerBudget {

    private int remainder;

    /**
     * @param columns        with liquid, per player
     * @param chunks         all near ones together
     * @param chunksOfPlayer this many a single player has
     * @return effort for {@link ColumnRunner#run}
     */
    int next(int columns, int chunks, int chunksOfPlayer) {
        remainder += columns * ColumnRunner.WET * chunks;
        int effort = remainder / chunksOfPlayer;
        remainder %= chunksOfPlayer;
        return effort;
    }

    /** One column in dry chunks per player, rounded up. */
    static int dry(int chunks, int chunksOfPlayer) {
        return (chunks - 1) / chunksOfPlayer + 1;
    }
}
