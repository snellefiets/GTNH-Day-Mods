package com.snellefiets.daycreatures.ground;

import java.util.List;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Journey;

/** Turns a goal of an animal into what it does one after the other. */
interface Plans {

    /** @param journey only for {@code SPREAD} */
    List<Act> make(Goal goal, Journey journey);
}
