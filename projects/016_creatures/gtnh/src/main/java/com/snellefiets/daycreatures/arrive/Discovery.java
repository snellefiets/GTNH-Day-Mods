package com.snellefiets.daycreatures.arrive;

import java.util.List;
import java.util.Random;

import net.minecraft.world.World;

import com.snellefiets.daycreatures.life.Habitat;
import com.snellefiets.daycreatures.life.Ledger;
import com.snellefiets.daycreatures.life.LedgerData;
import com.snellefiets.daycreatures.life.LifeRunner;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.Meadow;
import com.snellefiets.daycreatures.place.Population;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.Tree;

/**
 * Finds out what grows around the players. In an area nobody has been to before animals may already live. After that
 * they look after themselves.
 */
final class Discovery {

    /** With less grass than this it is no meadow, 0 to 1. */
    private static final float SOME_GRASS = 0.1F;

    private final World world;
    private final Wildlife wildlife;
    private final Random random;

    Discovery(World world, Wildlife wildlife, Random random) {
        this.world = world;
        this.wildlife = wildlife;
        this.random = random;
    }

    /** The trees around this point have to be known already. */
    void look(double x, double z) {
        LedgerData data = LedgerData.of(world);
        Ledger ledger = data.ledger;
        long now = world.getTotalWorldTime();
        Habitat habitat = ledger.habitatAt(x, z);
        if (habitat == null) {
            if (!isWorthIt(x, z)) return;
            habitat = new Habitat((int) Math.floor(x), (int) Math.floor(z), 0, now);
            habitat.round = ledger.round;
            ledger.add(habitat);
        } else if (!wildlife.atlas.ready(habitat.x, habitat.z, Population.AREA)) {
            return;
        }
        habitat.seen = now;
        habitat.trees = trees(habitat.x, habitat.z, Weights.FOOD).size();
        float grass = Meadow.share(wildlife.look, habitat.x, habitat.z);
        if (grass != Habitat.UNKNOWN) habitat.grass = grass;
        float water = Meadow.water(wildlife.look, habitat.x, habitat.z);
        if (water != Habitat.UNKNOWN) habitat.water = water;
        data.markDirty();
        if (trees(habitat.x, habitat.z, Population.AREA).isEmpty() && habitat.grass < SOME_GRASS) {
            ledger.remove(habitat);
        } else {
            LifeRunner.explored(world, habitat, random);
        }
    }

    private List<Tree> trees(double x, double z, double distance) {
        return wildlife.atlas.near(x, z, distance);
    }

    private boolean isWorthIt(double x, double z) {
        List<Tree> trees = trees(x, z, Population.AREA);
        trees.removeIf(tree -> !tree.reachesCrown());
        if (Population.isWood(trees.size())) return true;
        return Meadow.share(wildlife.look, (int) Math.floor(x), (int) Math.floor(z)) >= SOME_GRASS;
    }
}
