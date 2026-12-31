package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.snellefiets.daylib.api.control.WorldSetting;

/** How the animals live from round to round, to be changed while the game runs. */
public final class HabitsSettings {

    private static final int LARGEST_LITTER = 8;
    private static final int FURTHEST = 512;
    private static final int LARGEST_HOME = 200;

    private HabitsSettings() {}

    public static List<WorldSetting> all() {
        List<WorldSetting> all = new ArrayList<>();
        for (Species species : Species.values()) all.addAll(of(species.name + ".", species.habits));
        return all;
    }

    private static List<WorldSetting> of(String prefix, Habits habits) {
        List<WorldSetting> all = new ArrayList<>(homes(prefix, habits));
        // Squirrels have to visit each other first, how likely young are then is in the config
        if (!habits.visits) all.addAll(young(prefix, habits));
        all.add(
            new WorldSetting(
                prefix + "newcomer_chance",
                "How likely one of them comes from far away, for each area and round, 0 to 1",
                () -> habits.chanceOfNewcomer,
                to -> habits.chanceOfNewcomer = (float) to).between(0, 1));
        return all;
    }

    private static List<WorldSetting> young(String prefix, Habits habits) {
        return Arrays.asList(
            new WorldSetting(
                prefix + "young_chance",
                "How likely it has young in a round, 0 to 1",
                () -> habits.chanceOfYoung,
                to -> habits.chanceOfYoung = (float) to).between(0, 1),
            new WorldSetting(
                prefix + "most_young",
                "So many young at once at most",
                () -> habits.largestLitter,
                to -> habits.largestLitter = (int) Math.round(to)).between(habits.smallestLitter, LARGEST_LITTER));
    }

    private static List<WorldSetting> homes(String prefix, Habits habits) {
        return Arrays.asList(
            new WorldSetting(
                prefix + "home",
                "Its home reaches this far around the middle, in blocks",
                () -> habits.home,
                to -> habits.home = to).between(2, LARGEST_HOME),
            new WorldSetting(
                prefix + "furthest_move",
                "Its next home is at most this far from the old one, in blocks",
                () -> habits.furthestMove,
                to -> habits.furthestMove = to).between(habits.shortestMove, FURTHEST));
    }
}
