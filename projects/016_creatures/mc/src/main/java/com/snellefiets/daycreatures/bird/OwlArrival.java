package com.snellefiets.daycreatures.bird;

import java.util.List;
import java.util.Random;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.seat.Seat;
import com.snellefiets.daycreatures.seat.SeatReader;
import com.snellefiets.daycreatures.tree.Tree;

/** Owls appear in the crown of a tree. */
public final class OwlArrival implements Arrival {

    /** In blocks. */
    private static final int AROUND = 24;
    private static final int TRIES = 24;
    /** From the trunk, in blocks. */
    private static final int WIDEST = 2;

    @Override
    public boolean isReady(Wildlife wildlife, double x, double z) {
        return Arrival.isLoaded(wildlife, x, z, AROUND) && wildlife.atlas.ready(x, z, AROUND);
    }

    @Override
    public boolean suits(Wildlife wildlife, double x, double z) {
        return !wildlife.atlas.near(x, z, AROUND)
            .isEmpty();
    }

    @Override
    public AnimalLife arrive(Level world, double x, double z) {
        Aviary aviary = Aviary.of(world);
        List<Tree> trees = aviary.wildlife.atlas.near(x, z, AROUND);
        Random random = Wildlife.of(world).random;
        for (int i = 0; i < TRIES && !trees.isEmpty(); i++) {
            Tree tree = trees.get(random.nextInt(trees.size()));
            Seat seat = SeatReader.crown(aviary.look, tree.x + shift(random), tree.z + shift(random));
            if (seat == null || !isHidden(world, seat)) continue;
            EntityOwl owl = new EntityOwl(world);
            owl.snapTo(seat.x, seat.y, seat.z, random.nextFloat() * 360, 0);
            return owl.life();
        }
        return null;
    }

    private static int shift(Random random) {
        return random.nextInt(2 * WIDEST + 1) - WIDEST;
    }

    private static boolean isHidden(Level world, Seat seat) {
        double nearest = Arrival.nearestPlayer(world, seat.x, seat.z);
        return nearest >= Species.OWL.habits.unseen && nearest <= Weights.AROUND;
    }
}
