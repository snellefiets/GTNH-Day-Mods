package com.snellefiets.daycreatures.place;

import com.snellefiets.daycreatures.life.Habitat;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.WaterLook;

/** How much of an area is grass, and how much is water. */
public final class Meadow {

    // In blocks
    private static final int REACH = 28;
    private static final int STEP = 8;
    /** In the shade of the trees only this part of it grows. */
    private static final float SHADE = 0.3F;
    /** Less than this many of a hundred columns loaded, and nobody can say. */
    private static final int ENOUGH_PERCENT = 60;

    private Meadow() {}

    /** What one column adds to it, 0 to 1. */
    private interface Column {

        float share(int x, int z);
    }

    /** @return 0 to 1, or {@link Habitat#UNKNOWN} if too little of it is loaded */
    public static float share(BlockLook look, int middleX, int middleZ) {
        return average(look, middleX, middleZ, (x, z) -> grass(look, x, z));
    }

    /** How much of it is water to dive in, 0 to 1, or {@link Habitat#UNKNOWN}. */
    public static float water(WaterLook look, int middleX, int middleZ) {
        Waters waters = new Waters(look);
        return average(look, middleX, middleZ, (x, z) -> {
            double surface = waters.onTop(x, z);
            return surface != Waters.NONE && waters.depth(x, surface, z) >= Waters.DIVABLE ? 1 : 0;
        });
    }

    private static float average(BlockLook look, int middleX, int middleZ, Column column) {
        float sum = 0;
        int columns = 0;
        int loaded = 0;
        for (int x = middleX - REACH; x <= middleX + REACH; x += STEP) {
            for (int z = middleZ - REACH; z <= middleZ + REACH; z += STEP) {
                columns++;
                if (!look.loaded(x, z)) continue;
                loaded++;
                sum += column.share(x, z);
            }
        }
        return loaded * 100 < columns * ENOUGH_PERCENT ? Habitat.UNKNOWN : sum / loaded;
    }

    private static float grass(BlockLook look, int x, int z) {
        int feet = Shelter.surface(look, x, z);
        if (feet < BlockLook.BOTTOM || !look.isGrass(x, feet - 1, z)) return 0;
        return look.top(x, z) >= feet ? SHADE : 1;
    }
}
