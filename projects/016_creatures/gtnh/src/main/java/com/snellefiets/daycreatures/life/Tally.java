package com.snellefiets.daycreatures.life;

import java.util.Locale;

/** What has happened to one species in made-up countries. */
final class Tally {

    double sum;
    int most;
    int fewest = Integer.MAX_VALUE;
    /** Around the player in the middle. */
    double aroundSum;
    int mostAround;
    int rounds;
    int roundsWithout;

    void add(int count, int around) {
        rounds++;
        sum += count;
        most = Math.max(most, count);
        fewest = Math.min(fewest, count);
        aroundSum += around;
        mostAround = Math.max(mostAround, around);
        if (around == 0) roundsWithout++;
    }

    double average() {
        return sum / rounds;
    }

    double averageAround() {
        return aroundSum / rounds;
    }

    @Override
    public String toString() {
        return String.format(
            Locale.ROOT,
            "%.1f in the whole country (%d to %d), %.1f around the player (at most %d, none in %d %% of the rounds)",
            average(),
            fewest,
            most,
            averageAround(),
            mostAround,
            100 * roundsWithout / rounds);
    }
}
