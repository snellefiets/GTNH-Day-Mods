package com.snellefiets.daywaterflows.sealing;

/** Hears what has come out of looking for leaks. Two that are equal are the same one, and hear it only once. */
public interface SealingListener {

    void sealed(SealingResult result);
}
