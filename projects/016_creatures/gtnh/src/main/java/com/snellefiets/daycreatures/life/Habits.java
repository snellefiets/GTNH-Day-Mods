package com.snellefiets.daycreatures.life;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.snellefiets.daycreatures.mind.Weights;

/** The numbers that make one species different from the next. Distances in blocks, times in rounds. */
public final class Habits {

    /** What it lives on, how much of it each round, and how much that feeds it, 0 to 1. */
    final Food food;
    final float meal;
    float fills = 0.35F;

    /** Its home reaches this far around its middle. */
    public double home;
    /** From the middle of one home to the next, 0 if they do not care. */
    double spacing;
    /** Its home is up to this far from the middle of the area it lives in. */
    double strays;

    double shortestMove;
    double furthestMove;

    int shortestLife;
    int longestLife;

    /** Whoever has young needs another one within this distance. */
    double partner;
    float chanceOfYoung;
    int smallestLitter = 1;
    int largestLitter = 1;
    /** Two of them have to meet for a while first. */
    boolean visits;

    int trees;
    float grass;
    /** How much deep water, 0 for those that live on land. */
    float water;

    /** How many live in an area that nobody has seen before, and how likely it is that there are any. */
    int settlers = 1;
    float chanceOfSettlers = 1;
    /**
     * How likely somebody new comes, for each sector and round, and how many are enough to keep them away. About three
     * sectors lie around each animal, together that is one in three rounds.
     */
    float chanceOfNewcomer = 1 / 9F;
    int enough = 2;
    /** It likes to live where others of its kind do. */
    boolean herds;
    /** Whom it hunts. */
    List<Prey> prey = Collections.emptyList();
    /** Who is afraid of it although it does not hunt them. */
    List<Species> frightens = Collections.emptyList();
    /** How much is left when one of these has died. */
    public float remains;
    /** How much a meal of that feeds it, 0 if it does not eat it. */
    public float scavenges;

    /** Closer than this to a player none appears. That is further than Minecraft draws an animal of this size. */
    public double unseen;
    /** From here on it is a real animal. */
    public double appears;
    /** Without a player this close it is only remembered again. */
    public double lonely;

    Habits(Food food, float meal) {
        this.food = food;
        this.meal = meal;
    }

    Habits home(double home, double spacing, double strays) {
        this.home = home;
        this.spacing = spacing;
        this.strays = strays;
        return this;
    }

    Habits moves(double shortest, double furthest) {
        shortestMove = shortest;
        furthestMove = furthest;
        return this;
    }

    Habits lives(int shortest, int longest) {
        shortestLife = shortest;
        longestLife = longest;
        return this;
    }

    Habits visits(double furthest) {
        visits = true;
        partner = furthest;
        return this;
    }

    Habits young(double partner, float chance, int smallest, int largest) {
        this.partner = partner;
        chanceOfYoung = chance;
        smallestLitter = smallest;
        largestLitter = largest;
        return this;
    }

    Habits needs(int trees, float grass) {
        this.trees = trees;
        this.grass = grass;
        return this;
    }

    /** Beside the water it needs trees or grass, one of them is enough. */
    Habits needsWater(float share) {
        water = share;
        return this;
    }

    Habits settles(int settlers, float chance) {
        this.settlers = settlers;
        chanceOfSettlers = chance;
        return this;
    }

    Habits newcomers(float chance, int enough) {
        chanceOfNewcomer = chance;
        this.enough = enough;
        return this;
    }

    Habits herds() {
        herds = true;
        return this;
    }

    /** @param snack how much its own food feeds it, only enough to get by for a while */
    Habits hunts(float snack, Prey... prey) {
        fills = snack;
        this.prey = Arrays.asList(prey);
        return this;
    }

    Habits frightens(Species... others) {
        frightens = Arrays.asList(others);
        return this;
    }

    Habits leaves(float remains) {
        this.remains = remains;
        return this;
    }

    /** @param snack how much its own food feeds it, only enough to get by for a while */
    Habits scavenges(float snack, float carrion) {
        fills = snack;
        scavenges = carrion;
        return this;
    }

    Habits seen(double unseen, double appears, double lonely) {
        this.unseen = unseen;
        this.appears = appears;
        this.lonely = lonely;
        return this;
    }

    /** {@code null} if it does not hunt this species. */
    Prey prey(Species species) {
        for (Prey one : prey) if (one.species == species) return one;
        return null;
    }

    int lifespan(Random random) {
        return shortestLife + random.nextInt(longestLife - shortestLife + 1);
    }

    int litter(Random random) {
        return smallestLitter + random.nextInt(largestLitter - smallestLitter + 1);
    }

    /** Is one home a whole neighbourhood away from the next? */
    boolean keepsApart() {
        return spacing >= Weights.SPACING;
    }
}
