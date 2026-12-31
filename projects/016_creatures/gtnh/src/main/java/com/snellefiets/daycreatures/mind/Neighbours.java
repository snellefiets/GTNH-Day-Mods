package com.snellefiets.daycreatures.mind;

import java.util.function.Predicate;

/** Who has to make room. There is no grid: every animal has a circle around it that moves along. */
public final class Neighbours {

    private Neighbours() {}

    /** Were enough others at its place before it came? */
    public static boolean tooMany(Member one, Iterable<Member> all, double distance, int together) {
        if (one.named || one.small) return false;
        int before = 0;
        for (Member other : all) {
            if (other == one || other.small || other.distanceToPlace(one.placeX(), one.placeZ()) > distance) continue;
            if (first(other, one) && ++before >= together) return true;
        }
        return false;
    }

    static boolean first(Member a, Member b) {
        if (a.named != b.named) return a.named;
        if (a.placeSince() != b.placeSince()) return a.placeSince() < b.placeSince();
        return a.number < b.number;
    }

    /** May one more come to this point? Those on their way there count, {@code one} itself does not. */
    public static boolean room(Member one, Iterable<Member> all, double x, double z, double distance, int together) {
        return isRoom(all, other -> other != one && other.distanceToPlace(x, z) <= distance, together);
    }

    /** May a new one appear at this point? There somebody counts too who has only just set out to another place. */
    public static boolean roomToAppear(Iterable<Member> all, double x, double z, double distance, int together) {
        return isRoom(
            all,
            other -> other.distanceToPlace(x, z) <= distance || Math.hypot(other.x - x, other.z - z) <= distance,
            together);
    }

    private static boolean isRoom(Iterable<Member> all, Predicate<Member> isThere, int together) {
        int there = 0;
        for (Member other : all) if (!other.small && isThere.test(other) && ++there >= together) return false;
        return true;
    }
}
