package com.snellefiets.daywaterflows.sealing;

import com.snellefiets.daywaterflows.flow.ISides;

/**
 * What the sealing rules need from the world. Unlike with flowing, everything here is the way it really is, also where
 * nothing may flow yet. In the game {@link ChunkSealer} is behind it, in the unit test a grid of numbers.
 */
public interface ISealingWorld extends ISides {

    int NONE = 0;

    /**
     * Which liquid stands here? A source, that is a full block, is a number greater than 0, a different one for every
     * liquid. Old flowing, that is partial or falling, is the same number with a minus in front.
     */
    int read(int x, int y, int z);

    /** Air or something that liquid washes away. */
    boolean isFree(int x, int y, int z);

    /** Has the chunk at this spot already got the sealing for this liquid behind it? */
    boolean isReady(int liquid, int x, int z);

    /** Does this liquid get a tight border, or does only its old flowing get removed? */
    boolean needsSeal(int liquid);

    /** There was old flowing here, now there is air here. */
    void clear(int x, int y, int z);

    /** A solid block goes here. */
    void seal(int x, int y, int z);

    /** This source stays open. It can flow as soon as it may. */
    void staysOpen(int x, int y, int z);
}
