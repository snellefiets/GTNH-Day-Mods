package com.snellefiets.daycreatures.life;

/** What grows in the world and feeds the animals. It is only a number, no block changes. */
public enum Food {

    NUTS("Nuts", 0.2F),
    GRASS("GrassFood", 0.25F),
    SEEDS("Seeds", 0.3F),
    /** And berries. */
    BEETLES("Beetles", 0.3F),
    /** And buds. */
    LEAVES("Leaves", 0.2F),
    FISH("Fish", 0.2F),
    /** What is left of the dead. It does not grow, half of it is spoiled after each round. */
    CARRION("Carrion", 0) {

        @Override
        float grown(float level) {
            return level / 2;
        }

        @Override
        float atFirst() {
            return 0;
        }
    };

    /** Even where everything is eaten up something is left to grow again. */
    private static final float SPROUTS = 0.01F;

    /** Stored in saved worlds. */
    final String key;
    private final float growth;

    Food(String key, float growth) {
        this.key = key;
        this.growth = growth;
    }

    /** How much of it there is before anybody has been there. */
    float atFirst() {
        return 1;
    }

    /**
     * What there is one round later. It grows fastest where about half of it is left.
     *
     * @param level from 0, eaten up, to 1, untouched
     */
    float grown(float level) {
        return Math.min(1, level + growth * level * (1 - level) + SPROUTS);
    }
}
