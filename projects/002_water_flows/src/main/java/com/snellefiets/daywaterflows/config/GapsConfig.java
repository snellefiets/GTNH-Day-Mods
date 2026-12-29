package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "gaps" in config/daywaterflows.cfg. */
@Config(modid = DayWaterFlows.MOD_ID, category = "gaps")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class GapsConfig {

    /** Applies at once, everything else here only after a restart. */
    @Config.Comment("A pipe, a fence or another block with gaps lets 1/8 block of water through every this many ticks. 20 ticks are one second. Higher is slower.")
    @Config.DefaultInt(20)
    @Config.RangeInt(min = 1, max = 1200)
    public static volatile int ticksPerStep;

    /** The first sealing only knows the chunks next door, so it must not get any farther. */
    @Config.Comment("Water finds its way through at most this many blocks with gaps in a row.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 1, max = 15)
    @Config.RequiresMcRestart
    public static int distance;

    @Config.Comment({ "Water seeps through these blocks as well, although the game takes them for full ones.",
        "The names are like minecraft:hopper." })
    @Config.DefaultStringList({ "dayhopperplus:hopper_plus" })
    @Config.RequiresMcRestart
    public static String[] alsoLeaky;

    @Config.Comment("These blocks are always watertight, even if they have gaps. The names are like minecraft:fence.")
    @Config.DefaultStringList({})
    @Config.RequiresMcRestart
    public static String[] watertight;

    private GapsConfig() {}
}
