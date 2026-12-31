package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.DayCreaturesConfig;
import com.snellefiets.daylib.api.ServerThread;

/** Finds out what becomes of all species over many rounds, in countries that only exist for that. */
public final class Forecast {

    private static final int COUNTRIES = 6;
    /** From the middle to the edge, in blocks. */
    static final int SIZE = 420;
    static final List<double[]> MIDDLE = Collections.singletonList(Country.MIDDLE);
    private static final AtomicBoolean IS_RUNNING = new AtomicBoolean();

    private Forecast() {}

    /**
     * Takes some seconds, in a thread of its own.
     *
     * @param tell gets names and values in turn, in the thread of the server
     * @return why it does not begin, {@code null} if it has
     */
    public static String start(int rounds, Consumer<Object[]> tell) {
        if (!IS_RUNNING.compareAndSet(false, true)) return "another forecast is still running";
        Limits limits = limits();
        Thread thread = new Thread(() -> {
            try {
                Object[] result = describe(rounds, run(COUNTRIES, rounds, limits));
                ServerThread.run(() -> tell.accept(result));
            } catch (RuntimeException error) {
                DayCreatures.LOG.error("The forecast has failed", error);
                ServerThread.run(() -> tell.accept(new Object[] { "failed", String.valueOf(error) }));
            } finally {
                IS_RUNNING.set(false);
            }
        }, "Day Creatures forecast");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
        return null;
    }

    /** As they are in the config right now. */
    private static Limits limits() {
        Limits limits = new Limits(MIDDLE).young(DayCreaturesConfig.chanceOfYoung / 100F);
        for (Species species : Species.values()) limits.most(species, DayCreaturesConfig.mostAround(species));
        return limits;
    }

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

    private static Object[] describe(int rounds, Map<Species, Tally> tallies) {
        List<Object> result = new ArrayList<>();
        result.add("rounds");
        result.add(rounds);
        tallies.forEach((species, tally) -> {
            result.add(species.name);
            result.add(tally.toString());
        });
        return result.toArray();
    }
}
