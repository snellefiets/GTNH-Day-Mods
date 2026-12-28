package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "performance" in config/daywaterflows.cfg. All values apply at once, even in the running game. */
@Config(modid = DayWaterFlows.MOD_ID, category = "performance")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class PerformanceConfig {

    @Config.Comment({ "This many rings of chunks around the player's chunk are near. There it flows at full speed.",
        "0 is only the player's own chunk, 2 are 5x5 chunks, 8 are 17x17. A larger area needs more time." })
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 0, max = 8)
    public static volatile int nearRings;

    @Config.Comment({
        "How many flowing blocks the mod moves on per tick in all far chunks together. The far runners are not included.",
        "Higher lets distant water flow faster, but needs more time. 0 = only the far runners still move water there." })
    @Config.DefaultInt(64)
    @Config.RangeInt(min = 0, max = 10000)
    public static volatile int farBlocks;

    @Config.Comment({
        "Maximum time the mod may use per tick, near and far together, in microseconds. One tick may take 50000.",
        "Whatever does not fit is done in the next one: then water flows slower, but nothing is lost." })
    @Config.DefaultInt(2000)
    @Config.RangeInt(min = 100, max = 20000)
    public static volatile int timeMicroseconds;

    private PerformanceConfig() {}
}
