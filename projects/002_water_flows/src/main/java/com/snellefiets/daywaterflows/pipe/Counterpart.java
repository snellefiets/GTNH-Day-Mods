package com.snellefiets.daywaterflows.pipe;

/** What is in front of the opening of intake or outlet. It is always about exactly one step. */
public interface Counterpart {

    /** Why nothing at all works here right now. {@code null} if everything is fine. */
    PipeEndState obstacle();

    /**
     * Which liquid is there here? Changes nothing.
     *
     * @param only only this one, or {@code null} for any
     * @return {@code null} if none
     */
    String offers(String only);

    /** @return whether there is really one step less now */
    boolean give(String liquid);

    /**
     * Does one more step fit in? Changes nothing.
     *
     * @param only this liquid, or {@code null} for any
     */
    boolean fits(String only);

    /** @return whether there is really one step more now */
    boolean accept(String liquid);
}
