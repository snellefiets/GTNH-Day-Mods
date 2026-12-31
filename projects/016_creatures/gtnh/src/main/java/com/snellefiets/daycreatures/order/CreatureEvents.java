package com.snellefiets.daycreatures.order;

import java.util.LinkedHashMap;
import java.util.Map;

/** What the animals report, and what each word means. */
public final class CreatureEvents {

    public static final String HURT = "hurt";
    public static final String DIED = "died";
    public static final String FLEES = "flees";
    public static final String CALMS_DOWN = "calms_down";
    public static final String GETS_NOWHERE = "gets_nowhere";
    public static final String CAUGHT = "caught";
    public static final String WAS_CAUGHT = "was_caught";
    public static final String BORN = "born";
    public static final String ORDER_DONE = "order_done";
    public static final String ORDER_FAILED = "order_failed";
    public static final String FORECAST = "forecast";

    private static final Map<String, String> ALL = new LinkedHashMap<>();

    static {
        ALL.put(
            HURT,
            "Somebody or something has hurt it. by: who, amount: in half hearts, doing: what it did just then");
        ALL.put(DIED, "It has died. why: the reason");
        ALL.put(FLEES, "It begins to run away. from: whom, if it knows, distance: in blocks");
        ALL.put(
            CALMS_DOWN,
            "It stops running away. seconds: how long it ran, got: blocks from where it began to where it is now");
        ALL.put(
            GETS_NOWHERE,
            "It moved a lot in the last 10 seconds but is still almost where it was. walked and got: in blocks, doing");
        ALL.put(CAUGHT, "It has caught somebody to eat. prey: whom");
        ALL.put(WAS_CAUGHT, "A hunter has caught it, it is gone. by: who");
        ALL.put(BORN, "A young one was born. parent: whose");
        ALL.put(ORDER_DONE, "It has done what it was told. command: what");
        ALL.put(ORDER_FAILED, "It could not do what it was told. command: what, why: the reason");
        ALL.put(FORECAST, "The answer to the command forecast. For each species: average, fewest and most");
    }

    private CreatureEvents() {}

    public static Map<String, String> all() {
        return ALL;
    }
}
