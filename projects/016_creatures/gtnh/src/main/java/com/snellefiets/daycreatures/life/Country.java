package com.snellefiets.daycreatures.life;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Made-up woods, meadows and rivers without Minecraft, to see what becomes of the animals over many rounds. */
final class Country {

    static final double[] MIDDLE = { 0, 0 };
    private static final double ONLY_WOODS = 10;
    /**
     * From one river to the next, how far each of them winds, and from its middle to the last deep water. In blocks.
     */
    private static final double RIVERS = 260;
    private static final double WINDING = 40;
    private static final double RIVER_REACHES = 36;
    /** Of an area with a river right through its middle, 0 to 1. */
    private static final float MOST_WATER = 0.3F;

    final Random random;
    final Ledger ledger = new Ledger();
    final Limits limits;
    /** Around these places every round counts. */
    private final List<double[]> centres;
    private long now;

    /** @param limits for somebody in the {@link #MIDDLE} */
    Country(int seed, List<double[]> centres, Limits limits) {
        random = new Random(seed);
        this.centres = centres;
        this.limits = limits;
    }

    /** Somebody walks through all of it. */
    Country explore(int size) {
        return explore(size, 0);
    }

    /** The same without any meadows. */
    Country exploreWoods(int size) {
        return explore(size, ONLY_WOODS);
    }

    private Country explore(int size, double more) {
        double phase = random.nextDouble() * 100;
        for (int i = 0; i < size * size / 200; i++) {
            int x = random.nextInt(2 * size) - size;
            int z = random.nextInt(2 * size) - size;
            if (ledger.habitatAt(x, z) != null) continue;
            // Big woods and big meadows, with something in between
            double wood = Math.sin((x + phase) / 70) + Math.sin((z - phase) / 90) + random.nextDouble() - 0.5 + more;
            boolean isWood = wood > 0;
            Habitat habitat = new Habitat(x, z, isWood ? random.nextInt(40) : random.nextInt(4), now);
            habitat.grass = isWood ? 0.1F + random.nextFloat() * 0.3F : 0.4F + random.nextFloat() * 0.6F;
            habitat.water = water(x + phase, z);
            habitat.round = ledger.round;
            ledger.add(habitat);
            Scene scene = census().scene(Sector.at(x, z), Vitals.NEVER);
            new Newcomers(ledger, scene, limits, random).first(habitat, now);
        }
        return this;
    }

    private static float water(double x, double z) {
        double across = x + Math.sin(z / WINDING) * WINDING;
        double fromRiver = Math.abs(across - Math.rint(across / RIVERS) * RIVERS);
        return MOST_WATER * (float) Math.max(0, 1 - fromRiver / RIVER_REACHES);
    }

    private Census census() {
        return new Census(ledger, Collections.emptyList());
    }

    void round() {
        ledger.round++;
        now += 1000;
        for (Sector sector : census().rota()
            .due(ledger.round, centres)) {
            // Each round takes a new look at everybody, as in the game
            while (census().advance(sector, limits, now, random)) now++;
        }
    }

    int around(Species species, double[] middle) {
        int count = 0;
        for (Remembered one : ledger.animals()) {
            if (one.species == species && Limits.isAround(middle, one.x, one.z)) count++;
        }
        return count;
    }

    Map<Species, Integer> count() {
        Map<Species, Integer> count = new EnumMap<>(Species.class);
        for (Species species : Species.values()) count.put(species, 0);
        for (Remembered one : ledger.animals()) count.merge(one.species, 1, Integer::sum);
        return count;
    }
}
