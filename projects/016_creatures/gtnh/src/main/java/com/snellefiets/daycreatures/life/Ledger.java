package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;

import com.snellefiets.daycreatures.mind.Weights;

/** What the world remembers: the animals nobody is near, and the areas somebody has been to. */
public final class Ledger {

    static final int MOST_ANIMALS = 2000;
    static final int MOST_HABITATS = 2000;
    /** Whatever turns up next to a known area later than this was only overlooked before. */
    static final int EXPLORING_TICKS = 5 * 60 * 20;

    private final Map<UUID, Remembered> animals = new LinkedHashMap<>();
    private final SectorMap<Remembered> homes = new SectorMap<>();
    private final List<Habitat> habitats = new ArrayList<>();
    private final SectorMap<Habitat> areas = new SectorMap<>();
    /** Counts the rounds of this world. */
    public int round;

    // Animals ----------------------------------------------------------------------------------

    public Collection<Remembered> animals() {
        return Collections.unmodifiableCollection(animals.values());
    }

    /** All that live within this distance, and some a little further away. */
    public void around(double x, double z, double distance, Consumer<Remembered> task) {
        homes.around(x, z, distance, task);
    }

    SectorMap<Remembered> homes() {
        return homes;
    }

    /** If there are too many, the one nobody has seen for the longest time is forgotten. */
    public void add(Remembered one) {
        take(one.id);
        animals.put(one.id, one);
        homes.add(one.x, one.z, one);
        if (animals.size() <= MOST_ANIMALS) return;
        Remembered oldest = one;
        for (Remembered other : animals.values()) if (other.seen < oldest.seen) oldest = other;
        take(oldest.id);
    }

    /** @return the animal, or {@code null} if it is not remembered */
    public Remembered take(UUID id) {
        Remembered one = animals.remove(id);
        if (one != null) homes.remove(one.x, one.z, one);
        return one;
    }

    private void move(Remembered one, double x, double z) {
        homes.remove(one.x, one.z, one);
        one.x = x;
        one.z = z;
        homes.add(x, z, one);
    }

    /** Carries out what an animal decided that nobody can see. */
    void apply(Remembered one, Individual decided, long now, Random random) {
        // Too many were born before it was its turn, and it was forgotten
        if (!animals.containsKey(one.id)) return;
        switch (decided.decision) {
            case DIE:
                take(one.id);
                break;
            case MOVE_ON:
                move(one, decided.goalX, decided.goalZ);
                one.vitals.arrived = now;
                break;
            case YOUNG:
                bear(one, decided.litter, random);
                break;
            default:
        }
    }

    void bear(Remembered parent, int litter, Random random) {
        for (int i = 0; i < litter; i++) add(young(parent, random));
    }

    /** A child of a remembered animal, born right beside it. */
    private static Remembered young(Remembered parent, Random random) {
        Species species = parent.species;
        return new Remembered(
            newId(random),
            species,
            parent.traits.passOn(species, random),
            parent.vitals.child(parent.id, species, parent.vitals.arrived + 1, random))
                .at(parent.x, parent.z, parent.seen);
    }

    /** A new adult that lives at this place. It is remembered from now on. */
    Remembered settler(Species species, Places.Place place, long now, Random random) {
        Vitals vitals = Vitals.settler(species, now, random);
        vitals.trees = place.habitat.trees;
        vitals.round = round;
        Remembered one = new Remembered(newId(random), species, Traits.roll(species, random), vitals)
            .at(place.middle[0], place.middle[1], place.habitat.seen);
        add(one);
        return one;
    }

    private static UUID newId(Random random) {
        return new UUID(random.nextLong(), random.nextLong());
    }

    // Areas ------------------------------------------------------------------------------------

    Collection<Habitat> habitats() {
        return habitats;
    }

    SectorMap<Habitat> areas() {
        return areas;
    }

    /** The one this point belongs to, or {@code null}. */
    public Habitat habitatAt(double x, double z) {
        return Scene.habitatAt(areas, x, z);
    }

    /** Something lies there that nobody is near any more. */
    public void leaveCarrion(double x, double z, float amount) {
        Carrion.add(habitatAt(x, z), amount);
    }

    public void add(Habitat habitat) {
        habitats.add(habitat);
        areas.add(habitat.x, habitat.z, habitat);
        if (habitats.size() <= MOST_HABITATS) return;
        Habitat oldest = habitats.get(0);
        for (Habitat other : habitats) if (other.seen < oldest.seen) oldest = other;
        remove(oldest);
    }

    public void remove(Habitat habitat) {
        habitats.remove(habitat);
        areas.remove(habitat.x, habitat.z, habitat);
    }

    /**
     * Did nobody look for this species around here yet? This is about the area and not about its animals: otherwise a
     * new one would come out of the next wood as soon as somebody kills one.
     */
    boolean isNewLand(Habitat habitat, Species species) {
        boolean[] isNew = { true };
        long found = habitat.found(species);
        areas.around(habitat.x, habitat.z, Weights.SPACING, other -> {
            Long before = other.found(species);
            boolean close = other.distanceSquared(habitat.x, habitat.z) < Weights.SPACING * Weights.SPACING;
            if (other == habitat || before == null || !close) return;
            boolean wellKnown = found - before > EXPLORING_TICKS;
            if (wellKnown || species.habits.keepsApart() && other.first) isNew[0] = false;
        });
        return isNew[0];
    }
}
