package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "liquids" in config/daywaterflows.cfg. */
@Config(modid = DayWaterFlows.MOD_ID, category = "liquids")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class LiquidsConfig {

    /** On a server its list applies. GTNHLib sends it at login and creates a new array for it. */
    @Config.Comment({ "What flows in the Overworld, one line per liquid: name;flows;seal",
        "Possible are water and creosote. With no in second place it stays as in Minecraft." })
    @Config.DefaultStringList({ "water;yes;yes", "creosote;yes;no" })
    @Config.RequiresMcRestart
    @Config.Sync
    public static String[] liquids;

    private LiquidsConfig() {}
}
