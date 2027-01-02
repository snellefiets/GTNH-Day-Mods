package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.messenger.Strategy;

/** Category "messengers" in config/daywaterflows.cfg. All values apply at once, even in the running game. */
@Config(modid = DayWaterFlows.MOD_ID, category = "messengers")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class MessengerConfig {

    @Config.Comment({
        "Now and then messengers go far through connected water. If one finds a place that is clearly fuller, that place gives water to where it came from.",
        "So long lakes, rivers and ditches fill up again from far away, as far as the world is loaded. Off = only the runners even out levels." })
    @Config.DefaultBoolean(true)
    public static volatile boolean enabled;

    @Config.Comment({
        "Which way the messengers take. ZIGZAG goes straight ahead and turns somewhere else at every shore.",
        "SHORE goes along the shore and looks out into the water now and then." })
    @Config.DefaultEnum("ZIGZAG")
    public static volatile Strategy strategy;

    @Config.Comment({ "This many messengers set off together.",
        "More of them keep up with stronger pumps, but need more time, and an open leak loses more water." })
    @Config.DefaultInt(4)
    @Config.RangeInt(min = 1, max = 1000)
    public static volatile int count;

    @Config.Comment({ "A messenger goes this many blocks at most. It never leaves the loaded chunks.",
        "Higher finds fuller water farther away, but needs more time." })
    @Config.DefaultInt(10000)
    @Config.RangeInt(min = 1, max = 100000)
    public static volatile int distance;

    @Config.Comment({
        "After a find the blocks around both places share too, this many rings of neighbors. 0 = only the two blocks themselves, 6 = 13x13 blocks.",
        "Higher moves more water with every find, but needs more time." })
    @Config.DefaultInt(6)
    @Config.RangeInt(min = 0, max = 100000)
    public static volatile int rings;

    @Config.Comment("The next messengers set off after this many ticks. 20 ticks are one second. Higher needs less time.")
    @Config.DefaultInt(200)
    @Config.RangeInt(min = 1, max = 72000)
    public static volatile int interval;

    @Config.Comment({ "The same as long as at least one of the last messengers has moved water.",
        "Lower fills up faster while water is missing, but needs more time." })
    @Config.DefaultInt(20)
    @Config.RangeInt(min = 1, max = 72000)
    public static volatile int intervalAfterFind;

    private MessengerConfig() {}
}
