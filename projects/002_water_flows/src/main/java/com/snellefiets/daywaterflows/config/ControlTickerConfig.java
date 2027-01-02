package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "leveling" in config/daywaterflows.cfg. All values apply at once, even in the running game. */
@Config(modid = DayWaterFlows.MOD_ID, category = "leveling")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class ControlTickerConfig {

    @Config.Comment({
        "In the near area this many runners per player check one column of blocks each. Whatever got stuck there wakes up, and the water level evens out.",
        "More of them make large lakes sink faster, but need more time. 0 = none." })
    @Config.DefaultInt(4)
    @Config.RangeInt(min = 0, max = 64)
    public static volatile int nearRunners;

    @Config.Comment("The near runners check their next columns every this many ticks. 20 ticks are one second. Higher needs less time.")
    @Config.DefaultInt(1)
    @Config.RangeInt(min = 1, max = 1200)
    public static volatile int nearInterval;

    @Config.Comment({
        "Outside the near area this many runners check one column of blocks each, for all far chunks together.",
        "More of them repair distant lakes sooner, but need more time. 0 = none." })
    @Config.DefaultInt(4)
    @Config.RangeInt(min = 0, max = 64)
    public static volatile int farRunners;

    @Config.Comment("The far runners check their next columns every this many ticks. 20 ticks are one second. Higher needs less time.")
    @Config.DefaultInt(1)
    @Config.RangeInt(min = 1, max = 1200)
    public static volatile int farInterval;

    @Config.Comment({
        "When a runner checks a block at the surface, it gives some of its liquid to a lower one up to this many blocks away. 0 = not at all.",
        "This only counts for the runners. The messengers have a distance of their own." })
    @Config.DefaultInt(32)
    @Config.RangeInt(min = 0, max = 64)
    public static volatile int range;

    @Config.Comment({
        "If the water beside a block is a little higher, a runner follows it this many blocks and fetches some from where it is clearly higher.",
        "So long ditches fill up to the end. Longer ditches need a higher value, and that takes more time. 0 = not at all." })
    @Config.DefaultInt(64)
    @Config.RangeInt(min = 0, max = 256)
    public static volatile int followRange;

    @Config.Comment("Runners and messengers even out levels from this difference on, in eighths of a block.")
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 2, max = 8)
    public static volatile int minDifference;

    @Config.Comment("When a player moves in or next to water, whatever got stuck within this many blocks wakes up. 0 = off.")
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 0, max = 8)
    public static volatile int playerRadius;

    private ControlTickerConfig() {}
}
