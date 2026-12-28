package com.snellefiets.daywaterflows.compat;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** What machines that drive through water see there. */
public final class DrillView {

    private DrillView() {}

    /** Does this liquid count as air right now, because such a machine is asking? */
    public static boolean isAir(IBlockAccess world, Block liquid) {
        return TunnelBores.isFree(world, liquid) || world instanceof World && DrillCarts.isFree((World) world, liquid);
    }
}
