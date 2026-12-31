package com.snellefiets.daycreatures.order;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import com.snellefiets.daycreatures.mind.Goal;

/** Words for what an animal does by itself. */
public final class Doing {

    public static final String FLIES = "flies";
    public static final String SITS = "sits";
    public static final String SLEEPS = "sleeps";
    public static final String PREENS = "preens";
    public static final String LOOKS_AROUND = "looks around";
    // Only those that live in the water
    public static final String SWIMS = "swims";
    public static final String DIVES = "dives";
    public static final String FLOATS = "floats on its back";
    /** It has got away and waits until it dares to go on. */
    public static final String RECOVERS = "recovers from a fright";
    public static final String SEEKS_FOOD = "looks for food";

    /** All there are, for whoever has never seen them. */
    public static final String WORDS = String.join(", ", all());

    private Doing() {}

    private static Set<String> all() {
        Set<String> words = new LinkedHashSet<>();
        for (Order.Kind kind : Order.Kind.values()) words.add(kind.doing);
        for (Goal goal : Goal.values()) words.add(of(goal));
        words.addAll(Arrays.asList(of(null), RECOVERS, FLIES, SITS, PREENS, SWIMS, DIVES, FLOATS));
        return words;
    }

    /** @param goal {@code null} while it makes up its mind */
    public static String of(Goal goal) {
        if (goal == null) return "thinks";
        return switch (goal) {
            case FLEE -> Order.Kind.FLEE.doing;
            case SLEEP -> SLEEPS;
            case FORAGE -> SEEKS_FOOD;
            case EXPLORE -> LOOKS_AROUND;
            case VISIT -> "visits somebody";
            case REST -> Order.Kind.REST.doing;
            case SPREAD -> "moves to a new home";
            case WATCH -> "watches somebody";
            case HIDE -> "hides";
            case HUNT -> Order.Kind.HUNT.doing;
            case EAT -> Order.Kind.EAT.doing;
        };
    }
}
