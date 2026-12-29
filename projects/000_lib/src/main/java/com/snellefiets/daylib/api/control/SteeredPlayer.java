package com.snellefiets.daylib.api.control;

/**
 * A player whom a mod moves and no human plays. Whoever watches the world tells them apart by this, and gets to know
 * them only through the mod that brings them along.
 */
public interface SteeredPlayer {

    /** What it is, as in {@link Sight#kind}. Together with its id that is the name of the thing. */
    String thingKind();
}
