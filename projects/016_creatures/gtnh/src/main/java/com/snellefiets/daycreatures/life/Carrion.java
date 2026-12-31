package com.snellefiets.daycreatures.life;

import com.snellefiets.daycreatures.mind.Weights;

/**
 * What the dead leave behind for others where nobody is there to see it. Close to a player it is lying on the ground
 * instead.
 */
public final class Carrion {

    /** A hunter leaves this part of its prey. */
    public static final float LEFTOVERS = 0.5F;
    /** So far around its home a scavenger finds it, in blocks. */
    private static final double FINDS = 96;
    /** Nobody eats more of it in one round. */
    private static final float MEAL = 0.25F;
    /** Even without any it is worth something to live there. */
    private static final float SOMETHING = 0.1F;

    private Carrion() {}

    /** @param part how much of it nobody has eaten yet, 0 to 1 */
    static void leave(Scene scene, Individual dead, float part) {
        // Whoever walks around leaves something real as soon as it is really gone
        if (dead.isSeen) return;
        add(Scene.habitatAt(scene.habitats, dead.x, dead.z), dead.species.habits.remains * part);
    }

    static void add(Habitat habitat, float amount) {
        if (habitat != null) habitat.setLevel(Food.CARRION, Math.min(1, habitat.level(Food.CARRION) + amount));
    }

    /** One round. It goes where there is most of it. */
    static void eat(Scene scene, Individual one) {
        float feeds = one.species.habits.scavenges;
        if (feeds == 0 || one.named || one.vitals.fed >= Weights.SATED) return;
        Habitat best = best(scene, one.x, one.z);
        if (best == null) return;
        float got = Math.min(MEAL, best.level(Food.CARRION));
        best.setLevel(Food.CARRION, best.level(Food.CARRION) - got);
        one.vitals.feed(got * feeds);
    }

    /** {@code null} if there is no known area around. */
    private static Habitat best(Scene scene, double x, double z) {
        Habitat[] best = new Habitat[1];
        scene.habitats.around(x, z, FINDS, habitat -> {
            if (habitat.distanceSquared(x, z) > FINDS * FINDS) return;
            if (best[0] == null || habitat.level(Food.CARRION) > best[0].level(Food.CARRION)) best[0] = habitat;
        });
        return best[0];
    }

    /** How good this place is for a scavenger. */
    static float supply(Scene scene, Habitat place) {
        return best(scene, place.x, place.z).level(Food.CARRION) + SOMETHING * place.supply(Food.BEETLES);
    }
}
