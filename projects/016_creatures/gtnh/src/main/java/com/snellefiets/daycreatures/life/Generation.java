package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.snellefiets.daycreatures.life.Life.Wish;
import com.snellefiets.daycreatures.mind.Weights;

/**
 * One round for one species in one {@link Scene}. Whoever was in a place first keeps it, so it makes no difference who
 * is asked first. Knows nothing about Minecraft.
 */
final class Generation {

    private final Species species;
    private final Scene scene;
    private final Limits limits;
    private final Random random;
    /** All of the species, and those whose turn it is. */
    private final List<Individual> all;
    private final List<Individual> deciding = new ArrayList<>();

    private Generation(Species species, Scene scene, Limits limits, Random random) {
        this.species = species;
        this.scene = scene;
        this.limits = limits;
        this.random = random;
        all = scene.of(species);
        for (Individual one : scene.deciding) if (one.species == species) deciding.add(one);
    }

    /**
     * Lets food grow, and fills in the decision of each animal whose turn it is.
     *
     * @return everybody something happens to
     */
    static List<Individual> decide(Scene scene, Limits limits, Random random) {
        for (Habitat habitat : scene.growing) Meals.grow(habitat);
        List<Individual> changed = new ArrayList<>(scene.deciding);
        for (Species species : Species.values()) {
            changed.addAll(new Generation(species, scene, limits, random).decide());
        }
        return changed;
    }

    private List<Individual> decide() {
        for (Individual one : deciding) {
            one.vitals.pass(1, one.named);
            Meals.eat(one);
            Carrion.eat(scene, one);
        }
        List<Individual> surprised = hunt();
        List<Wish> wishes = new ArrayList<>();
        for (Individual one : deciding) wishes.add(Life.wish(one, isTaken(one), hasYoung(one)));
        for (int i = 0; i < deciding.size(); i++) {
            if (wishes.get(i) == Wish.DIE) deciding.get(i).decision = Decision.DIE;
        }
        move(wishes);
        if (species.habits.visits) {
            surprised.addAll(new Visiting(species, scene, limits, random).arrange(deciding));
        } else if (limits.newOnes) {
            new Litters(species, scene, limits, random).arrive(deciding);
        }
        for (Individual one : deciding) if (one.decision == Decision.DIE) Carrion.leave(scene, one, 1);
        return surprised;
    }

    /** @return those that were caught although it was not their turn */
    private List<Individual> hunt() {
        List<Individual> caught = new ArrayList<>();
        Hunting hunting = new Hunting(scene, random);
        for (Individual one : deciding) {
            Individual prey = Hunting.isHungry(one) ? hunting.hunt(one) : null;
            if (prey != null && !prey.decides) caught.add(prey);
        }
        return caught;
    }

    /** Whoever has to go chooses before those that only want to. */
    private void move(List<Wish> wishes) {
        Places places = new Places(scene, limits, random);
        for (Wish wish : new Wish[] { Wish.LEAVE, Wish.WANDER }) {
            for (int i = 0; i < deciding.size(); i++) {
                if (wishes.get(i) == wish) goElsewhere(deciding.get(i), wish, places);
            }
        }
    }

    private boolean isTaken(Individual one) {
        for (Individual other : all) {
            if (other == one || !other.isAdult() || !other.isWithin(species.habits.spacing, one)) continue;
            if (first(other, one)) return true;
        }
        return isTooMuchForAPlayer(one);
    }

    /** Only after the limit has been lowered, or if somebody used a lot of spawn eggs. */
    private boolean isTooMuchForAPlayer(Individual one) {
        for (double[] player : limits.players) {
            if (!Limits.isAround(player, one.x, one.z)) continue;
            int before = 0;
            for (Individual other : all) {
                boolean counts = other != one && !other.named && Limits.isAround(player, other.x, other.z);
                if (counts && first(other, one)) before++;
            }
            if (before >= limits.most(species)) return true;
        }
        return false;
    }

    private boolean first(Individual a, Individual b) {
        if (a.named != b.named) return a.named;
        if (a.vitals.arrived != b.vitals.arrived) return a.vitals.arrived < b.vitals.arrived;
        return all.indexOf(a) < all.indexOf(b);
    }

    private boolean hasYoung(Individual one) {
        for (Individual other : all) if (!other.isAdult() && other.isWithin(Weights.WITH_YOUNG, one)) return true;
        return false;
    }

    private void goElsewhere(Individual one, Wish wish, Places places) {
        Places.Place place = places.find(one);
        if (place == null) {
            one.decision = Life.withoutPlace(one.vitals, wish);
            return;
        }
        one.moveTo(place.middle);
        one.vitals.trees = place.habitat.trees;
        one.vitals.moves(random);
    }
}
