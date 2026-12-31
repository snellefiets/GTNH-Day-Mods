package com.snellefiets.daycreatures.life;

/** One animal in the picture of a round, no matter if it walks around or is only remembered. */
public final class Individual {

    public final Species species;
    public final Vitals vitals;
    /** The middle of its home. */
    public final double x;
    public final double z;
    /** It has a name: it does not get old and never has to go. */
    public final boolean named;
    /** The area it lives in, {@code null} if nobody knows it. */
    Habitat habitat;

    /** The round it is looked at in, and if it is its turn then. */
    int round = Vitals.NEVER;
    boolean decides;
    /** Does it walk around in the world right now? */
    boolean isSeen;

    public Decision decision = Decision.STAY;
    /** Where to, for {@code MOVE_ON} and {@code SEEK}. */
    public double goalX;
    public double goalZ;
    /** How many, for {@code YOUNG}. */
    public int litter = 1;

    public Individual(Species species, Vitals vitals, double[] home, boolean named) {
        this.species = species;
        this.vitals = vitals;
        x = home[0];
        z = home[1];
        this.named = named;
    }

    double distanceSquared(double fromX, double fromZ) {
        return (x - fromX) * (x - fromX) + (z - fromZ) * (z - fromZ);
    }

    boolean isAdult() {
        return vitals.isAdult();
    }

    boolean isWithin(double distance, Individual other) {
        return distanceSquared(other.x, other.z) < distance * distance;
    }

    /** How many young are on their way. Those from rounds before do not come any more once it is its turn again. */
    int unborn() {
        if (decision == Decision.YOUNG) return litter;
        boolean isExpecting = vitals.due == Decision.YOUNG && (vitals.dueRound == round || !decides);
        return isExpecting ? vitals.litter : 0;
    }

    /** Where it lives after this round. A visit changes nothing. */
    double nextX() {
        return decision == Decision.MOVE_ON ? goalX : x;
    }

    double nextZ() {
        return decision == Decision.MOVE_ON ? goalZ : z;
    }

    void moveTo(double[] goal) {
        decision = Decision.MOVE_ON;
        goalX = goal[0];
        goalZ = goal[1];
    }

    /** It wants to have this many young. */
    void bears(int litter) {
        decision = Decision.YOUNG;
        this.litter = litter;
    }
}
