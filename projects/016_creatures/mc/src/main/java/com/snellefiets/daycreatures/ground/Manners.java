package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.ground.Wariness.Reaction;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Rhythm;

/** The numbers that make one animal of the ground move differently from the next. */
public final class Manners {

    public static final Manners HARE = new Manners(Species.HARE, new Wariness(23, 13, 9)).size(0.5F, 0.5F, 6)
        .speeds(0.7, 1, 1.7)
        .flight(7, 5, 24)
        .avoids(new Wariness(20, 8, 6), Reaction.WATCH)
        .runsWithDeer();

    public static final Manners MOUSE = new Manners(Species.MOUSE, new Wariness(0, 7, 5)).size(0.25F, 0.2F, 2)
        .speeds(0.85, 1, 1.2)
        .flight(4, 3, 10)
        .avoids(new Wariness(0, 9, 7), Reaction.DUCK)
        .fromCoverToCover()
        .climbs();
    public static final Manners FOX = new Manners(Species.FOX, new Wariness(32, 17, 17)).size(0.6F, 0.65F, 10)
        .speeds(0.8, 1.1, 1.75)
        .flight(12, 2, 32)
        .hunts(1.97)
        .roams(24)
        .sleeps(Rhythm.LATE, GroundPose.SLEEP);
    public static final Manners HEDGEHOG = new Manners(Species.HEDGEHOG, new Wariness(0, 8.5, 3)).size(0.35F, 0.3F, 6)
        .speeds(0.55, 0.7, 0.7)
        .flight(3, 1, 6)
        .avoids(new Wariness(0, 7, 3), Reaction.NONE)
        .sleeps(Rhythm.DAY, GroundPose.CURL)
        .curls();
    public static final Manners DEER = new Manners(Species.DEER, new Wariness(38, 0, 25)).size(0.9F, 1.3F, 16)
        .speeds(0.65, 0.95, 1.75)
        .flight(12, 3, 36)
        .avoids(new Wariness(20, 0, 8), Reaction.WATCH)
        .roams(16)
        .sleeps(Rhythm.LATE, GroundPose.CROUCH)
        .herd(24);
    /** Slow on land. In the water it moves with speeds of its own. */
    public static final Manners OTTER = new Manners(Species.OTTER, new Wariness(18, 0, 8)).size(0.6F, 0.4F, 8)
        .speeds(0.6, 0.9, 1.25)
        .flight(5, 2, 14)
        .avoids(new Wariness(14, 0, 7), Reaction.WATCH)
        .roams(6)
        .sleeps(Rhythm.NIGHT, GroundPose.CROUCH);

    final Species species;
    final Wariness wariness;

    /** Of an adult, in blocks. */
    public float width;
    public float height;
    public double health;

    // Compared to its usual speed
    double strolls;
    double travels;
    double flees;
    /** After its prey, only for a moment. */
    double chases;

    /** It runs this far before it turns, in blocks. */
    double leg;
    int fewestLegs;
    /** So far from whoever frightened it it feels safe, in blocks. */
    double safe;

    /** How it reacts to those that hunt it, {@code null} if nobody does. */
    Wariness hunted;
    /** And to a warning of others. */
    Reaction warned;
    /** So far it walks to have a look around, in blocks. */
    double roams = 12;
    Rhythm rhythm = Rhythm.NIGHT;
    GroundPose bed = GroundPose.CROUCH;
    /** It never stays in the open, and it is out at night too. */
    boolean needsCover;
    /** It rolls up instead of running away. */
    boolean curls;
    /** Others of its kind this close run along, in blocks. */
    double hears = 8;
    /** It stays with others of its kind, and does what they do. */
    boolean herd;
    /** If deer leap off it does not wait to see why. */
    boolean runsWithDeer;
    /** Up a wall it climbs. All others leap. */
    boolean climbs;
    /** So many blocks down it goes at once. Those that cannot climb do not get up again from further down. */
    int deepestStep = 1;

    private Manners(Species species, Wariness wariness) {
        this.species = species;
        this.wariness = wariness;
    }

    private Manners size(float width, float height, double health) {
        this.width = width;
        this.height = height;
        this.health = health;
        return this;
    }

    private Manners speeds(double strolls, double travels, double flees) {
        this.strolls = strolls;
        this.travels = travels;
        this.flees = flees;
        return this;
    }

    private Manners flight(double leg, int fewestLegs, double safe) {
        this.leg = leg;
        this.fewestLegs = fewestLegs;
        this.safe = safe;
        return this;
    }

    private Manners hunts(double chases) {
        this.chases = chases;
        return this;
    }

    private Manners fromCoverToCover() {
        needsCover = true;
        roams = 6;
        rhythm = Rhythm.NEVER;
        return this;
    }

    private Manners avoids(Wariness hunters, Reaction warning) {
        hunted = hunters;
        warned = warning;
        return this;
    }

    private Manners roams(double distance) {
        roams = distance;
        return this;
    }

    private Manners sleeps(Rhythm rhythm, GroundPose bed) {
        this.rhythm = rhythm;
        this.bed = bed;
        return this;
    }

    private Manners curls() {
        curls = true;
        return this;
    }

    private Manners herd(double hears) {
        herd = true;
        this.hears = hears;
        return this;
    }

    private Manners runsWithDeer() {
        runsWithDeer = true;
        return this;
    }

    private Manners climbs() {
        climbs = true;
        deepestStep = 3;
        return this;
    }
}
