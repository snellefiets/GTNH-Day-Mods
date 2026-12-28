package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "flow" in config/daywaterflows.cfg. */
@Config(modid = DayWaterFlows.MOD_ID, category = "flow")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class FlowConfig {

    /** Applies at once, everything else here only after a restart. */
    @Config.Comment("In the near area water moves on by one block every this many ticks. 5 is as fast as in Minecraft. Higher is slower.")
    @Config.DefaultInt(5)
    @Config.RangeInt(min = 1, max = 100)
    public static volatile int intervalTicks;

    /** On a server its value applies, because the client also calculates from it where water looks moving. */
    @Config.Comment("It flows sideways from this difference on, in steps of 1/8 block. At 1 it would never come to rest.")
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 2, max = 8)
    @Config.RequiresMcRestart
    @Config.Sync
    public static int minDifference;

    @Config.Comment("The last step of 1/8 block looks this many blocks far for an edge where it can fall down.")
    @Config.DefaultInt(4)
    @Config.RangeInt(min = 0, max = 16)
    @Config.RequiresMcRestart
    public static int edgeSearch;

    @Config.Comment({
        "If water gets stuck on a flat slope, it looks this many blocks far for a place that is 2 steps lower.",
        "This makes lakes drain much faster. 0 = off." })
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 0, max = 16)
    @Config.RequiresMcRestart
    public static int dipSearch;

    private FlowConfig() {}
}
