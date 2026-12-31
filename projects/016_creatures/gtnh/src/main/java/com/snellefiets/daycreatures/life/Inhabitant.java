package com.snellefiets.daycreatures.life;

import com.snellefiets.daycreatures.mind.Sociable;

/** An animal that is in the world right now and takes part in its life. */
public interface Inhabitant extends Sociable {

    Species species();

    AnimalLife life();
}
