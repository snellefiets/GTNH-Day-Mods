package com.snellefiets.daycreatures.arrive;

import com.snellefiets.daycreatures.bird.OwlArrival;
import com.snellefiets.daycreatures.ground.EntityDeer;
import com.snellefiets.daycreatures.ground.EntityFox;
import com.snellefiets.daycreatures.ground.EntityHare;
import com.snellefiets.daycreatures.ground.EntityHedgehog;
import com.snellefiets.daycreatures.ground.EntityMouse;
import com.snellefiets.daycreatures.ground.EntityOtter;
import com.snellefiets.daycreatures.ground.GroundArrival;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.squirrel.TreeArrival;

/** Where each species belongs. */
public final class Arrivals {

    private static final Arrival TREES = new TreeArrival();
    private static final Arrival HARES = GroundArrival.inTheGrass(Species.HARE, EntityHare::new);
    private static final Arrival MICE = GroundArrival.inTheGrass(Species.MOUSE, EntityMouse::new);
    private static final Arrival HEDGEHOGS = GroundArrival.inTheGrass(Species.HEDGEHOG, EntityHedgehog::new);
    private static final Arrival DEER = GroundArrival.inTheGrass(Species.DEER, EntityDeer::new);
    private static final Arrival OTTERS = GroundArrival.inTheWater(Species.OTTER, EntityOtter::new);
    private static final Arrival FOXES = GroundArrival.inTheGrass(Species.FOX, EntityFox::new);

    private static final Arrival OWLS = new OwlArrival();

    private Arrivals() {}

    /** {@code null} for those that come flying from far away. */
    public static Arrival of(Species species) {
        switch (species) {
            case HARE:
                return HARES;
            case MOUSE:
                return MICE;
            case HEDGEHOG:
                return HEDGEHOGS;
            case DEER:
                return DEER;
            case OTTER:
                return OTTERS;
            case FOX:
                return FOXES;
            case OWL:
                return OWLS;
            case CROW:
                return null;
            default:
                return TREES;
        }
    }
}
