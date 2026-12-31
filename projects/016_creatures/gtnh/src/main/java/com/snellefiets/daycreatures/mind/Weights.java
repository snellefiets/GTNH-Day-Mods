package com.snellefiets.daycreatures.mind;

/** Every number that shapes the character of the animals, in one place. Times are in ticks, 20 per second. */
public final class Weights {

    // How long a need takes from nothing to its full value
    static final float HUNGER_TICKS = 5 * 60 * 20;
    /** How well fed an animal is that needs just that long. */
    static final float CONTENT = 0.7F;
    static final float APPETITE = 1 + CONTENT;
    static final float CURIOSITY_TICKS = 150 * 20;
    static final float TIREDNESS_TICKS = 12 * 60 * 20;
    /** How long a full fright lasts. */
    static final float FEAR_TICKS = 8 * 20;

    /** Above this value fear decides alone. */
    public static final float AFRAID = 0.3F;
    /** Below this value a hiding animal comes out again. */
    public static final float CALM = 0.05F;

    static final float FORAGE = 1.0F;
    static final float EXPLORE = 1.1F;
    static final float REST = 0.9F;
    /** The shyest animal still counts a visit this much of the next tree, the boldest one just as much. */
    static final float SHY_VISIT = 0.6F;
    /** Chance moves every score up or down by at most this much. */
    static final float CHANCE = 0.15F;

    // How close a human may come, in blocks
    static final double RUNNING_SCARES = 8;
    static final double WALKING_SCARES = 3;
    static final double ANYONE_SCARES = 2;
    /** Faster than this counts as running, in blocks per tick. Walking is 0.216, sprinting 0.28. */
    public static final double RUNNING_PACE = 0.25;
    /** Slower than this counts as standing still. */
    public static final double STANDING_PACE = 0.03;

    // Among its own kind, distances in blocks
    /** Two that come this close notice each other. */
    public static final double MEETING = 4;
    /** Others further away than this do not push it anywhere. */
    static final double SEES_OTHERS = 24;
    static final double SHUNS_HOMES = 64;
    static final double FROM_OTHERS = 8;
    static final double FROM_HOMES = 0.5;
    static final double ONWARD = 0.5;
    /** Every animal turns off to one side by up to this many degrees, so they do not all run the same way. */
    public static final int TWIST = 40;

    // Where it lives, distances in blocks, times in rounds from one Tick Day to the next
    /** The home of an animal reaches this far around its middle. */
    public static final double HOME = 28;
    /** From the middle of one home to the next. */
    public static final double SPACING = 64;
    /** From its old home to a new one. */
    public static final double FAR_WAY = 128;
    public static final int SHORTEST_STAY = 2;
    public static final int LONGEST_STAY = 4;
    /** After this many rounds in a row without a place it dies. */
    public static final int TRIES = 3;
    /** Trees this close to the middle of its home feed it. */
    public static final double FOOD = 24;
    public static final int TREES_FOR_ONE = 4;
    public static final int ADULT = 2;
    /** Homes this close to each other belong to a parent and its young. */
    public static final double WITH_YOUNG = 32;

    // Hunger, from 0 to 1
    /** Whoever is hungrier than this looks for a better place. */
    public static final float HUNGRY = 0.35F;
    public static final float WELL_FED = 0.6F;
    /** From here on a hunter leaves everybody alone. */
    public static final float SATED = 0.75F;
    /** Less than this is left of its food: nobody stays here. */
    public static final float EATEN_UP = 0.2F;
    /** At least this much has to be left before there are young. */
    public static final float PLENTY = 0.6F;

    // Among neighbours
    /** How likely it goes to see another one in each round, 0 to 1. */
    public static final float SOCIABLE = 0.5F;
    /** How long a guest stays, in ticks. */
    public static final int VISIT_TICKS = 5 * 60 * 20;
    /** While it is on its own it likes trees this far away from the others. */
    public static final double SOLITUDE = 20;
    /** The limit of the config counts for a circle of this size. */
    public static final double AROUND = 128;

    private Weights() {}
}
