package com.snellefiets.daycreatures.squirrel;

import java.util.List;

import net.minecraft.world.World;

import com.snellefiets.daycreatures.DayCreaturesConfig;
import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Neighbours;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.Tree;

/** Squirrels appear in the crown of a tree. */
public final class TreeArrival implements Arrival {

    /** Trees this far from its last place are still its wood, in blocks. */
    private static final int NEARBY = 24;
    /** Rather a tree this much further away than one where it would be too crowded. */
    private static final double CROWDED = 100;

    @Override
    public boolean isReady(Wildlife wildlife, double x, double z) {
        return Arrival.isLoaded(wildlife, x, z, NEARBY) && wildlife.atlas.ready(x, z, NEARBY);
    }

    @Override
    public boolean suits(Wildlife wildlife, double x, double z) {
        return !trees(wildlife, x, z).isEmpty();
    }

    private static List<Tree> trees(Wildlife wildlife, double x, double z) {
        List<Tree> trees = wildlife.atlas.near(x, z, NEARBY);
        trees.removeIf(tree -> !tree.reachesCrown());
        return trees;
    }

    @Override
    public AnimalLife arrive(World world, double x, double z) {
        Tree tree = closest(world, x, z);
        if (tree == null) return null;
        EntitySquirrel squirrel = new EntitySquirrel(world);
        squirrel.mind()
            .settle(tree, tree.laneAwayFrom(x, z));
        return squirrel.life();
    }

    /** The closest tree out of sight, if possible one with room. */
    private static Tree closest(World world, double x, double z) {
        Wildlife wildlife = Wildlife.of(world);
        Tree best = null;
        double lowest = Double.MAX_VALUE;
        for (Tree tree : trees(wildlife, x, z)) {
            double nearest = Arrival.nearestPlayer(world, tree.middleX, tree.middleZ);
            if (nearest < Species.SQUIRREL.habits.unseen || nearest > Weights.AROUND) continue;
            boolean room = Neighbours.roomToAppear(
                wildlife.members(Species.SQUIRREL),
                tree.middleX,
                tree.middleZ,
                DayCreaturesConfig.distance,
                DayCreaturesConfig.maxTogether);
            double score = tree.distance(x, z) + (room ? 0 : CROWDED);
            if (score >= lowest) continue;
            lowest = score;
            best = tree;
        }
        Tree now = best == null ? null : wildlife.atlas.again(best);
        return now == null || !now.reachesCrown() ? null : now;
    }
}
