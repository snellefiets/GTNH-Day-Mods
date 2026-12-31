package com.snellefiets.daycreatures.control;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.order.CreatureEvents;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.order.Reports;
import com.snellefiets.daycreatures.order.Steerable;
import com.snellefiets.daylib.api.control.Sight;

/** What an animal has done lately. Finds out when that changes. */
final class Watched {

    private static final int LOOKS_PER_SECOND = 2;
    /** So often it says at most that it gets nowhere, in looks. */
    private static final int REPEATS = 40;
    /** In blocks within ten seconds. */
    private static final double WALKED_MUCH = 12;
    private static final double GOT_NOWHERE = 4;

    private final Track track = new Track();
    private String doing = "";
    /** Since it began to do that, in looks. */
    private int since;
    private int quiet;
    private double startX;
    private double startZ;

    /** Twice a second. */
    <T extends Entity & Steerable> void look(T animal) {
        track.add(animal.posX, animal.posZ);
        since++;
        quiet--;
        String now = animal.doing();
        if (!now.equals(doing)) changed(animal, now);
        boolean getsNowhere = track.isFull() && track.walked() >= WALKED_MUCH && track.got() <= GOT_NOWHERE;
        if (!getsNowhere || quiet > 0) return;
        quiet = REPEATS;
        Reports.tell(
            animal,
            CreatureEvents.GETS_NOWHERE,
            "walked",
            Math.round(track.walked()),
            "got",
            Math.round(track.got()),
            "doing",
            now);
    }

    private <T extends Entity & Steerable> void changed(T animal, String now) {
        String flees = Order.Kind.FLEE.doing;
        if (doing.equals(flees)) {
            long got = Math.round(Math.hypot(animal.posX - startX, animal.posZ - startZ));
            Reports.tell(animal, CreatureEvents.CALMS_DOWN, "seconds", since / LOOKS_PER_SECOND, "got", got);
        }
        if (now.equals(flees)) reportFlight(animal);
        doing = now;
        since = 0;
        startX = animal.posX;
        startZ = animal.posZ;
    }

    private static <T extends Entity & Steerable> void reportFlight(T animal) {
        Entity from = animal.threat();
        if (from == null) {
            Reports.tell(animal, CreatureEvents.FLEES);
        } else {
            long distance = Math.round(animal.getDistanceToEntity(from));
            Reports.tell(animal, CreatureEvents.FLEES, "from", Reports.nameOf(from), "distance", distance);
        }
    }

    void describe(Sight sight) {
        sight.with("doing_seconds", since / LOOKS_PER_SECOND)
            .with("walked_10s", Math.round(track.walked()))
            .with("got_10s", Math.round(track.got()));
    }
}
