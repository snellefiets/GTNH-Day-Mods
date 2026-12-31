package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.world.Awake;

/** All animals of a world at one moment, those that walk around and those that are only remembered. */
final class Census {

    /** Rounds before that are skipped. After so many of them nobody would be the same anyway. */
    private static final int MOST_ROUNDS = 12;

    private final Ledger ledger;
    private final List<Inhabitant> around;
    private final Map<Individual, Inhabitant> walking = new IdentityHashMap<>();
    private final Map<Individual, Remembered> remembered = new IdentityHashMap<>();

    /** @param around those that walk around */
    Census(Ledger ledger, List<Inhabitant> around) {
        this.ledger = ledger;
        this.around = around;
    }

    static Census of(Level world, Ledger ledger) {
        List<Inhabitant> around = new ArrayList<>();
        for (Entity one : Awake.everybody(world)) {
            if (one instanceof Inhabitant inhabitant && one.isAlive()) around.add(inhabitant);
        }
        return new Census(ledger, around);
    }

    /**
     * One more round for one sector.
     *
     * @return {@code false} if it has already seen all rounds
     */
    boolean advance(Sector sector, Limits limits, long now, Random random) {
        int reached = reached(sector);
        if (reached >= ledger.round) return false;
        Scene scene = scene(sector, Math.max(reached + 1, ledger.round - MOST_ROUNDS + 1));
        tell(Generation.decide(scene, limits, random), now, random);
        new Newcomers(ledger, scene, limits, random).come(now);
        return true;
    }

    /** Tells the rota how far each part of the world has got. */
    Rota rota() {
        Rota rota = new Rota();
        ledger.homes()
            .sectors()
            .forEach(entry -> {
                for (Remembered one : entry.getValue()) rota.note(entry.getKey(), one.vitals.round);
            });
        ledger.areas()
            .sectors()
            .forEach(entry -> { for (Habitat one : entry.getValue()) rota.note(entry.getKey(), one.round); });
        for (Inhabitant one : around) if (hasJoined(one)) rota.note(sectorOf(one), roundOf(one));
        return rota;
    }

    private static int roundOf(Inhabitant one) {
        return one.life()
            .vitals().round;
    }

    private static boolean hasJoined(Inhabitant one) {
        return roundOf(one) != Vitals.NEVER;
    }

    private static Sector sectorOf(Inhabitant one) {
        double[] home = one.life()
            .home();
        return Sector.at(home[0], home[1]);
    }

    /** The last round this sector has seen completely. */
    private int reached(Sector sector) {
        int reached = ledger.round;
        List<Remembered> animals = ledger.homes()
            .in(sector);
        for (Remembered one : animals) reached = Math.min(reached, one.vitals.round);
        List<Habitat> areas = ledger.areas()
            .in(sector);
        for (Habitat one : areas) reached = Math.min(reached, one.round);
        for (Inhabitant one : around) {
            if (hasJoined(one) && sectorOf(one).equals(sector)) reached = Math.min(reached, roundOf(one));
        }
        return reached;
    }

    /** Everything that matters for this round in this sector. Whoever has already seen it only watches. */
    Scene scene(Sector sector, int round) {
        Scene scene = new Scene(ledger.areas(), round);
        ledger.homes()
            .around(sector, Scene.NEIGHBOURS, one -> {
                Individual individual = one.asIndividual();
                remembered.put(individual, one);
                scene.add(individual, sector.contains(one.x, one.z) && one.vitals.round < round);
            });
        for (Inhabitant one : around) addWalking(scene, one, sector, round);
        List<Habitat> areas = ledger.areas()
            .in(sector);
        for (Habitat one : areas) if (one.round < round) scene.add(one);
        return scene;
    }

    /** Only those that walk around, and nobody decides anything. */
    Scene walking() {
        Scene scene = new Scene(ledger.areas(), ledger.round);
        for (Inhabitant one : around) scene.addSettled(asIndividual(one));
        return scene;
    }

    private static Individual asIndividual(Inhabitant one) {
        AnimalLife life = one.life();
        Individual individual = new Individual(one.species(), life.vitals(), life.home(), !one.isWild());
        individual.isSeen = true;
        return individual;
    }

    private void addWalking(Scene scene, Inhabitant one, Sector sector, int round) {
        AnimalLife life = one.life();
        double[] home = life.home();
        boolean decides = hasJoined(one) && life.vitals().round < round && sector.contains(home[0], home[1]);
        if (decides) life.lookAround();
        Individual individual = asIndividual(one);
        walking.put(individual, one);
        scene.add(individual, decides);
    }

    /** Tells each of them what it decided. */
    private void tell(List<Individual> changed, long now, Random random) {
        for (Individual one : changed) {
            Inhabitant animal = walking.get(one);
            if (animal == null) {
                ledger.apply(remembered.get(one), one, now, random);
            } else {
                animal.life()
                    .decided(one);
            }
        }
    }
}
