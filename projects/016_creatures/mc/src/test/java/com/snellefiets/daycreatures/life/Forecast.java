package com.snellefiets.daycreatures.life;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Finds out what becomes of all species over many rounds, in countries that only exist for that. */
final class Forecast {

    /** From the middle to the edge, in blocks. */
    static final int SIZE = 420;
    static final List<double[]> MIDDLE = Collections.singletonList(Country.MIDDLE);

    private Forecast() {}

    static Map<Species, Tally> run(int countries, int rounds, Limits limits) {
        Map<Species, Tally> tallies = new EnumMap<>(Species.class);
        for (Species species : Species.values()) tallies.put(species, new Tally());
        for (int seed = 0; seed < countries; seed++) {
            Country country = new Country(seed, MIDDLE, limits).explore(SIZE);
            for (int i = 0; i < rounds; i++) {
                country.round();
                count(country, tallies);
            }
        }
        return tallies;
    }

    static void count(Country country, Map<Species, Tally> tallies) {
        Map<Species, Integer> count = country.count();
        tallies.forEach((species, tally) -> tally.add(count.get(species), country.around(species, Country.MIDDLE)));
    }
}
