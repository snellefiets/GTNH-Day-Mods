package com.snellefiets.daycreatures.life;

/** What a hunter gets out of one species. */
final class Prey {

    final Species species;
    /** How likely it catches the one it tries, 0 to 1. */
    final float chance;
    /** How much one of them feeds it, 0 to 1. */
    final float fills;

    Prey(Species species, float chance, float fills) {
        this.species = species;
        this.chance = chance;
        this.fills = fills;
    }

    /** What an average try is worth. */
    float worth() {
        return chance * fills;
    }
}
