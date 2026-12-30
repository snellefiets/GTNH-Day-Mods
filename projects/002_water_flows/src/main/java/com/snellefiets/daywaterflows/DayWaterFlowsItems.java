package com.snellefiets.daywaterflows;

import com.snellefiets.daywaterflows.mop.ItemMopBucket;
import com.snellefiets.daywaterflows.mop.OneBlockKey;

import cpw.mods.fml.common.registry.GameRegistry;

/** All items of the mod that are not a block. The names are final after the first time playing. */
public final class DayWaterFlowsItems {

    public static final String MOP_BUCKET = "mop_bucket";

    public static ItemMopBucket mopBucket;

    private DayWaterFlowsItems() {}

    static void register() {
        OneBlockKey.register();
        mopBucket = new ItemMopBucket(MOP_BUCKET);
        GameRegistry.registerItem(mopBucket, MOP_BUCKET);
    }
}
