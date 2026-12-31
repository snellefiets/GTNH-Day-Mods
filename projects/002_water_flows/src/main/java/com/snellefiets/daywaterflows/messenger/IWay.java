package com.snellefiets.daywaterflows.messenger;

/** How a messenger gets across the surface, one block after the other. */
interface IWay {

    /** @return {@code false} if there is nowhere to go from here */
    boolean goOn();

    int x();

    int z();

    /** This many blocks count for the distance so far. */
    int gone();
}
