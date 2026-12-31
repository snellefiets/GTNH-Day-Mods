package com.snellefiets.daycreatures.bird;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.life.Remembered;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.seat.Seat;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.Tree;
import com.snellefiets.daycreatures.world.Rules;

/** Lets birds come flying from where nobody can see them yet. */
final class BirdSpawner {

    private static final int EVERY_TICKS = 10 * 20;
    /** One in so many times a troop really comes. */
    private static final int CHANCE = 6;
    /** Crows come sooner if there is something to eat. */
    private static final int CHANCE_OF_A_MEAL = 2;

    // Distances in blocks
    /** Whoever is this close to a player counts as around them. */
    private static final int AROUND = 128;
    private static final int CLOSEST = 48;
    private static final int NEAREST_FAR = 100;
    private static final int FURTHEST = 120;
    private static final int CLOSER = 12;
    private static final int ABOVE_GROUND = 25;
    private static final int HIGHEST = BlockLook.TOP - 5;
    private static final int LOOKS_AROUND = 48;

    /** With fewer trees and fewer seats on buildings than this, small birds do not come. */
    private static final int TREES = 5;
    private static final int BUILT_SEATS = 3;
    private static final int TRIES = 12;

    void tick(Level world) {
        if (world.getGameTime() % EVERY_TICKS != 0 || world.players()
            .isEmpty()) {
            return;
        }
        boolean isAllowed = Rules.letsAnimalsCome(world);
        if (!isAllowed || !world.isBrightOutside()) return;
        Aviary aviary = Aviary.of(world);
        for (Player player : world.players()) {
            // Looks at the surroundings ahead of time, so they are known when somebody comes
            boolean isKnown = aviary.seats.ready(player.getX(), player.getZ(), LOOKS_AROUND);
            aviary.wildlife.atlas.ready(player.getX(), player.getZ(), LOOKS_AROUND);
            if (player.isRemoved() || !isKnown) continue;
            for (BirdKind kind : BirdKind.TRAVELLERS) {
                if (Wildlife.of(world).random.nextInt(chance(aviary, player, kind)) == 0) come(aviary, player, kind);
            }
        }
    }

    private static int chance(Aviary aviary, Player player, BirdKind kind) {
        boolean isMeal = kind.isCrow() && aviary.wildlife.leftovers.areNear(player.getX(), player.getZ(), Feast.FINDS);
        return isMeal ? CHANCE_OF_A_MEAL : CHANCE;
    }

    /** @return how many have set out */
    static int come(Aviary aviary, Player player, BirdKind kind) {
        int room = kind.maxNearby() - around(aviary, player, kind);
        boolean hasSeats = !aviary.seats.near(player.getX(), player.getZ(), LOOKS_AROUND)
            .isEmpty();
        if (room <= 0 || !kind.isCrow() && !isHomely(aviary, player)) return 0;
        double[] start = start(aviary, player, kind);
        if (start == null) return 0;
        Random random = Wildlife.of(aviary.world).random;
        Troop troop = Troop.arriving(random);
        // Without a place to sit they only pass by
        if (!hasSeats) troop.leave(heading(start, player));
        int count = 1 + random.nextInt(Math.min(room, kind.maxTogether()));
        List<EntityBird> birds = create(player, kind, count);
        int come = 0;
        for (int i = 0; i < birds.size(); i++) {
            EntityBird bird = birds.get(i);
            bird.snapTo(start[0] + i * 1.5, start[1] + i, start[2] - i, random.nextFloat() * 360, 0);
            bird.mind()
                .join(troop);
            if (!aviary.world.addFreshEntity(bird)) continue;
            come++;
            if (kind.isCrow()) CrowNests.hasCome(bird);
        }
        return come;
    }

    /** Robins and tits come from nowhere, crows from their nests. There may be fewer of them, or none. */
    private static List<EntityBird> create(Player player, BirdKind kind, int count) {
        Level world = player.level();
        List<EntityBird> birds = new ArrayList<>();
        if (kind.isCrow() && LifeTask.goesOn(world)) {
            for (Remembered one : CrowNests.around(player, count, Wildlife.of(world).random)) {
                birds.add(CrowNests.call(world, one));
            }
            return birds;
        }
        for (int i = 0; i < count; i++) birds.add(create(world, kind));
        return birds;
    }

    private static EntityBird create(Level world, BirdKind kind) {
        if (kind == BirdKind.ROBIN) return new EntityRobin(world);
        return kind == BirdKind.BLUE_TIT ? new EntityBlueTit(world) : new EntityCrow(world);
    }

    private static int around(Aviary aviary, Player player, BirdKind kind) {
        int around = 0;
        for (Member member : aviary.herd(kind)
            .members()) {
            if (!member.named && Math.hypot(member.x - player.getX(), member.z - player.getZ()) <= AROUND) around++;
        }
        return around;
    }

    /** Are there enough trees or buildings? */
    private static boolean isHomely(Aviary aviary, Player player) {
        List<Tree> trees = aviary.wildlife.atlas.near(player.getX(), player.getZ(), LOOKS_AROUND);
        if (trees.size() >= TREES) return true;
        int built = 0;
        for (Seat seat : aviary.seats.near(player.getX(), player.getZ(), LOOKS_AROUND)) {
            if (seat.kind == Seat.Kind.BUILT) built++;
        }
        return built >= BUILT_SEATS;
    }

    private static double[] heading(double[] start, Player player) {
        double x = player.getX() - start[0];
        double z = player.getZ() - start[2];
        double length = Math.hypot(x, z);
        return new double[] { x / length, z / length };
    }

    /** High up and too far away to be seen. With a short view distance at least behind everybody's back. */
    private static double[] start(Aviary aviary, Player player, BirdKind kind) {
        Random random = Wildlife.of(aviary.world).random;
        for (int i = 0; i < TRIES; i++) {
            double angle = random.nextDouble() * 2 * Math.PI;
            double distance = NEAREST_FAR + random.nextInt(FURTHEST - NEAREST_FAR + 1);
            double[] point = furthest(aviary, player, angle, distance);
            if (point != null && !isSeen(aviary.world, point, kind.visible)) return point;
        }
        return null;
    }

    private static double[] furthest(Aviary aviary, Player player, double angle, double most) {
        for (double distance = most; distance >= CLOSEST; distance -= CLOSER) {
            double x = player.getX() + Math.cos(angle) * distance;
            double z = player.getZ() + Math.sin(angle) * distance;
            int top = aviary.look.top((int) Math.floor(x), (int) Math.floor(z));
            if (top < BlockLook.BOTTOM) continue;
            return new double[] { x, Math.min(HIGHEST, top + ABOVE_GROUND), z };
        }
        return null;
    }

    private static boolean isSeen(Level world, double[] point, double visible) {
        for (Player player : world.players()) if (Wildlife.sees(player, point, visible)) return true;
        return false;
    }
}
