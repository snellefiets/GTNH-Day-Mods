package com.snellefiets.daycreatures.ground;

/** How an animal of the ground holds itself. The server sends it to the players, the model draws it. */
public enum GroundPose {

    /** On all fours, standing or running. */
    STAND,
    /** Eating. */
    GRAZE,
    /** Upright, looking around. */
    SIT,
    /** Flat on the ground. */
    CROUCH,
    /** In mid-air. */
    LEAP,
    /** Up a wall, nose to the sky. */
    CLIMB,
    /** Low on its legs, step by step towards its prey. */
    STALK,
    /** Still, with its head to one side. */
    LISTEN,
    /** In mid-air, nose first down to a mouse. */
    POUNCE,
    /** On its belly, with its prey between its paws. */
    EAT,
    /** Curled up. */
    SLEEP,
    /** A ball with spines all around. */
    CURL,
    /** One paw forward, head back, ready to jump away. */
    NUDGE,
    /** In mid-air over the grass, with all legs stretched. */
    BOUND,
    /** In the water with its back and head above it. */
    SWIM,
    /** Under water. */
    DIVE,
    /** On its back in the water. */
    FLOAT,
    /** The same, with a fish between its paws. */
    FLOAT_EAT;

    private static final GroundPose[] ALL = values();

    static GroundPose of(int number) {
        return ALL[number >= 0 && number < ALL.length ? number : 0];
    }

    /** Then Minecraft's physics are off. */
    boolean isOffTheGround() {
        return this == LEAP || this == CLIMB || this == POUNCE || isInWater();
    }

    /** Then the water carries it, but only those that like to be there. */
    public boolean isInWater() {
        return this == SWIM || this == DIVE || this == FLOAT || this == FLOAT_EAT;
    }
}
