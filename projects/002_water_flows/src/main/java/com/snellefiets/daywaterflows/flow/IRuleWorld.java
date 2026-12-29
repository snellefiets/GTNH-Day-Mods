package com.snellefiets.daywaterflows.flow;

/**
 * What the flow rules need from the world, always from the view of a single liquid. In the game {@link FlowWorld} is
 * behind it, in the unit test a grid of numbers. Blocks with gaps are a {@link #WALL} too, only {@link SeepRules} asks
 * them for more.
 */
public interface IRuleWorld extends ISides {

    /** Nothing can go in here: solid block, another liquid, the border of the loaded world. */
    int WALL = -1;
    int FULL = 8;

    /**
     * Steps in this block, 0 to 8, or {@link #WALL}. 0 means: it is free. In the game this also remembers that
     * something
     * waits here: at the border of the loaded world, and where the sealing is still to come.
     */
    int level(int x, int y, int z);

    /**
     * Moves at most this many steps from the first pos to the second. What one loses, exactly the other one gets.
     *
     * @return steps that really moved
     */
    int move(int x, int y, int z, int toX, int toY, int toZ, int steps);

    /**
     * Fills exactly this block. The steps come from outside the world.
     *
     * @return steps that did not fit
     */
    int insert(int x, int y, int z, int steps);

    /** If there is liquid here, it gets its turn in the next round. */
    void wake(int x, int y, int z);

    /** A random number from 0 up to below the bound. */
    int random(int bound);
}
