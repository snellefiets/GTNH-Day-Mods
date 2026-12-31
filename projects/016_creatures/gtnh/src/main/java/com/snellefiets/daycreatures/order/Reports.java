package com.snellefiets.daycreatures.order;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daylib.api.control.Things;
import com.snellefiets.daylib.api.control.WorldControl;

/** Tells whoever watches what has happened to an animal. {@link CreatureEvents} says what the words mean. */
public final class Reports {

    /** Everybody who is no animal of this mod. */
    private static final String CREATURE = "creature";
    static final String WHY = "why";
    static final String COMMAND = "command";
    private static final String BY = "by";

    private Reports() {}

    public static void tell(Entity animal, String event, Object... namesAndValues) {
        if (WorldControl.isWatched()) WorldControl.tell(DayCreatures.MOD_ID, event, nameOf(animal), namesAndValues);
    }

    /** Something that is not about a single animal. */
    public static void tellAll(String event, Object... namesAndValues) {
        WorldControl.tell(DayCreatures.MOD_ID, event, null, namesAndValues);
    }

    public static String nameOf(Entity somebody) {
        String kind = somebody instanceof Steerable animal ? animal.kindName() : CREATURE;
        return Things.nameOf(kind, somebody);
    }

    public static void caught(Entity hunter, Entity prey) {
        tell(hunter, CreatureEvents.CAUGHT, "prey", nameOf(prey));
        tell(prey, CreatureEvents.WAS_CAUGHT, BY, nameOf(hunter));
    }

    public static void born(Entity parent, Entity young) {
        tell(young, CreatureEvents.BORN, "parent", nameOf(parent));
    }

    public static void died(Entity animal, String why) {
        tell(animal, CreatureEvents.DIED, WHY, why);
    }

    public static void hurt(Entity animal, String by, float amount) {
        tell(
            animal,
            CreatureEvents.HURT,
            BY,
            by,
            "amount",
            Math.round(amount * 10) / 10.0,
            "doing",
            ((Steerable) animal).doing());
    }
}
