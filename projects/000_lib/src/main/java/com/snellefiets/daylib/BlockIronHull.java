package com.snellefiets.daylib;

import com.snellefiets.daylib.api.MachineBlock;

/** The Iron Hull, a mere ingredient. It does nothing when placed. */
final class BlockIronHull extends MachineBlock {

    BlockIronHull() {
        super(DayLib.MOD_ID, DayLibBlocks.IRON_HULL);
    }
}
