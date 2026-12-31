package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.life.Habitat;
import com.snellefiets.daycreatures.place.Meadow;
import com.snellefiets.daycreatures.place.Pit;
import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.place.Waters;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.swim.Buoyancy;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.WorldLook;

/** Where animals of the ground live and appear by themselves. */
enum Landscape {

    MEADOW(16) {

        @Override
        double feet(Wildlife wildlife, int x, int z) {
            int feet = Shelter.surface(wildlife.look, x, z);
            boolean isGood = feet >= BlockLook.BOTTOM && wildlife.look.isGrass(x, feet - 1, z)
                && !Pit.isTrap(wildlife.look, x, feet, z);
            return isGood ? feet : NONE;
        }

        @Override
        float share(WorldLook look, int x, int z) {
            return Meadow.share(look, x, z);
        }
    },
    /** The water may be at the edge of the area an otter lives in. */
    LAKE(32) {

        @Override
        double feet(Wildlife wildlife, int x, int z) {
            double surface = wildlife.waters.onTop(x, z);
            boolean isGood = surface != Waters.NONE && wildlife.waters.depth(x, surface, z) >= Waters.DIVABLE
                && wildlife.waters.hasAir(x, surface, z);
            return isGood ? surface - Buoyancy.DRAUGHT : NONE;
        }

        @Override
        float share(WorldLook look, int x, int z) {
            return Meadow.water(look, x, z);
        }
    };

    static final double NONE = Waters.NONE;

    /** So far around a point it looks for a spot, in blocks. */
    final int around;

    Landscape(int around) {
        this.around = around;
    }

    /** @return the height for the feet of an animal in this column, {@link #NONE} if it does not belong there */
    abstract double feet(Wildlife wildlife, int x, int z);

    /** How much of an area is what they live in, 0 to 1 or {@link Habitat#UNKNOWN}. */
    abstract float share(WorldLook look, int x, int z);
}
