package com.snellefiets.daycreatures.ground;

import java.util.List;

import com.snellefiets.daycreatures.tree.BlockLook;

/** Makes sure now and then that an animal is not stuck in a pit. */
final class PitWatch {

    private static final int LOOK_AROUND_TICKS = 40 * 20;

    private final EntityGroundAnimal animal;
    private int nextLookAround;
    private boolean foundNoWay;

    PitWatch(EntityGroundAnimal animal) {
        this.animal = animal;
        nextLookAround = animal.getRNG()
            .nextInt(LOOK_AROUND_TICKS);
    }

    /** The last plan failed on the way. */
    void foundNoWay() {
        foundNoWay = true;
    }

    /**
     * There is a meal in a pit too, so it does not notice by itself that it is in one.
     *
     * @return empty if it is free to go
     */
    List<Act> wayOut(BlockLook look) {
        boolean looksAround = foundNoWay || animal.ticksExisted >= nextLookAround;
        if (looksAround) nextLookAround = animal.ticksExisted + LOOK_AROUND_TICKS;
        foundNoWay = false;
        return Escape.find(animal, look, looksAround);
    }
}
