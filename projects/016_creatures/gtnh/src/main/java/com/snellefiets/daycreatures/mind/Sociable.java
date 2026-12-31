package com.snellefiets.daycreatures.mind;

/** An animal that pays attention to others of its kind. */
public interface Sociable {

    Member member();

    /** Has it no name? */
    boolean isWild();
}
