package com.snellefiets.daywaterflows.flow;

/** Tells where water gets through a block in which it cannot stand itself. */
public interface ISides {

    /**
     * Does water get into this block or out of it here? Everything in which water can stand says no, just like stone.
     *
     * @param side as in {@link Sides}, also down and up
     */
    boolean isOpen(int x, int y, int z, int side);
}
