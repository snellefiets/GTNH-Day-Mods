package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.DayCreaturesConfig;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Neighbours;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.tree.Tree;

/** The others of its kind, as one squirrel sees them. */
final class Company {

    /** Two that lost sight of each other for this long stop again when they meet. */
    private static final int STRANGERS_TICKS = 60 * 20;
    private static final int MOST_REMEMBERED = 32;
    /** It likes trees a little further away from the others than it has to be. */
    private static final double MARGIN = 4;
    /** A newborn stays this close to its parent. */
    private static final double FOLLOW = 8;
    /** Close enough for company, a journey ends here. */
    private static final double WITH_OTHERS = 14;
    /** A guest finds the other one anywhere in its home, in blocks. */
    private static final double MATE_RANGE = 2 * Weights.HOME;
    private static final int TREES_TO_COMPARE = 6;
    private static final int TREES_TO_CHOOSE_FROM = 12;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    /** How the others see it. */
    final Member member;
    /** Others it has met, and when it last saw them close by. */
    private final Map<Integer, Integer> met = new HashMap<>();
    private EntitySquirrel parent;

    Company(SquirrelMind mind) {
        this.mind = mind;
        animal = mind.animal;
        member = new Member(animal.getEntityId());
    }

    List<Member> herd() {
        return mind.wildlife()
            .members(Species.SQUIRREL);
    }

    /** {@code null} if it is no longer around. */
    EntitySquirrel animalOf(Member other) {
        Entity entity = animal.worldObj.getEntityByID(other.number);
        return entity instanceof EntitySquirrel ? (EntitySquirrel) entity : null;
    }

    /** Remembers everybody close by. @return somebody it has not seen for a while, or {@code null} */
    Member meet() {
        Member stranger = null;
        int now = animal.ticksExisted;
        for (Member other : herd()) {
            if (other == member || !other.meets(member)) continue;
            Integer last = met.put(other.number, now);
            if (last == null || now - last > STRANGERS_TICKS) stranger = other;
        }
        if (met.size() > MOST_REMEMBERED) {
            met.values()
                .removeIf(last -> now - last > STRANGERS_TICKS);
        }
        return stranger;
    }

    boolean isTooMuch() {
        return Neighbours.tooMany(member, herd(), DayCreaturesConfig.distance, DayCreaturesConfig.maxTogether);
    }

    /** May it come here too? */
    boolean hasRoom(double x, double z) {
        return hasRoom(x, z, DayCreaturesConfig.distance);
    }

    private boolean hasRoom(double x, double z, double distance) {
        return Neighbours.room(member, herd(), x, z, distance, DayCreaturesConfig.maxTogether);
    }

    /** Those with room, if possible with a little more of it than necessary. */
    List<Tree> withRoom(List<Tree> trees) {
        List<Tree> free = withRoom(trees, DayCreaturesConfig.distance + MARGIN);
        return free.isEmpty() ? withRoom(trees, DayCreaturesConfig.distance) : free;
    }

    private List<Tree> withRoom(List<Tree> trees, double distance) {
        List<Tree> free = new ArrayList<>();
        for (Tree tree : trees) if (hasRoom(tree.middleX, tree.middleZ, distance)) free.add(tree);
        return free;
    }

    /** Is none of the others around this tree, or on its way there? Nobody runs away from a guest. */
    boolean isAlone(Tree tree) {
        for (Member other : herd()) {
            boolean close = other.distanceToPlace(tree.middleX, tree.middleZ) < Weights.SOLITUDE;
            if (other != member && close && !isGuest(other)) return false;
        }
        return true;
    }

    private boolean isGuest(Member other) {
        EntitySquirrel one = animalOf(other);
        return one != null && one.mind()
            .roaming()
            .isVisiting();
    }

    /** The closest of the others, no matter if there or on the way there, {@code null} if none is within reach. */
    Member closest(double reach) {
        Member closest = null;
        for (Member other : herd()) {
            if (other == member || other.small) continue;
            double distance = other.distanceToPlace(animal.posX, animal.posZ);
            if (distance >= reach) continue;
            reach = distance;
            closest = other;
        }
        return closest;
    }

    /** One of the first few trees, rather a close one to the next of its kind. {@code null} if it is alone. */
    Tree oneBesideMate(List<Tree> trees) {
        Member mate = closest(MATE_RANGE);
        if (mate == null) return null;
        Tree best = null;
        double shortest = Double.MAX_VALUE;
        for (int i = 0; i < TREES_TO_COMPARE; i++) {
            Tree tree = trees.get(
                mind.random()
                    .nextInt(Math.min(TREES_TO_CHOOSE_FROM, trees.size())));
            double distance = mate.distanceToPlace(tree.middleX, tree.middleZ);
            if (distance >= shortest) continue;
            shortest = distance;
            best = tree;
        }
        return best;
    }

    boolean isClose() {
        return closest(WITH_OTHERS) != null;
    }

    /** The one this newborn belongs to, {@code null} if it is not around or not needed any more. */
    private EntitySquirrel parent() {
        UUID id = animal.vitals().parent;
        if (id == null || !member.small) return null;
        if (parent != null && parent.isEntityAlive() && parent.worldObj == animal.worldObj) return parent;
        parent = null;
        for (Member other : herd()) {
            EntitySquirrel candidate = animalOf(other);
            if (candidate != null && candidate.getUniqueID()
                .equals(id)) {
                parent = candidate;
            }
        }
        return parent;
    }

    boolean followsParent() {
        return parent() != null;
    }

    boolean lostParent() {
        EntitySquirrel parent = parent();
        return parent != null && parent.member()
            .distanceToPlace(member.placeX(), member.placeZ()) > FOLLOW && besideParent() != null;
    }

    /** The tree of the parent, {@code null} if it is already there. */
    Tree besideParent() {
        Member place = parent().member();
        Tree best = null;
        double shortest = Double.MAX_VALUE;
        for (Tree near : mind.treesInReach()) {
            double distance = near.distance(place.placeX(), place.placeZ());
            if (!near.reachesCrown() || mind.failedLately(near) || distance >= shortest) continue;
            shortest = distance;
            best = near;
        }
        return best == null || best.sameAs(mind.grip.tree()) ? null : best;
    }
}
