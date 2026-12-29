package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/**
 * Category "switches" in config/daywaterflows.cfg. The first two are only the preset for worlds in which nobody has
 * chosen yet, every other world has its own setting. They are switched in the running game, also from the thread of the
 * screen. So a changed field always gets a new value, the old one is never modified.
 */
@Config(modid = DayWaterFlows.MOD_ID, category = "switches")
public final class SwitchConfig {

    @Config.Comment({ "Main switch. With true everything stands still, just as it is right now.",
        "This is only the preset for worlds that are opened with this mod for the first time. Every world has its own setting:",
        "in the world list select it and click Water Flows, in game use the config menu of the mod or /water off and /water on.",
        "A dedicated server uses this value until someone switches it with the command." })
    @Config.DefaultBoolean(false)
    public static volatile boolean paused;

    @Config.Comment({ "Liquids that stand still, one name per line. Whatever is not listed here flows.",
        "Also only the preset. Switched like the main switch, for example with /water off water and /water on water." })
    @Config.DefaultStringList({})
    public static volatile String[] off;

    @Config.Comment({ "Helper for the GregTech pump. With true it gathers partial blocks into full ones for the pump.",
        "With false the pump only takes blocks that are already full and stops earlier." })
    @Config.DefaultBoolean(true)
    public static volatile boolean pumpHelper;

    @Config.Comment("Fluid intake and fluid outlet. With false they stand still and keep what is inside.")
    @Config.DefaultBoolean(true)
    public static volatile boolean pipes;

    @Config.Comment("Mop bucket. With false it does nothing and keeps its content.")
    @Config.DefaultBoolean(true)
    public static volatile boolean mopBucket;

    @Config.Comment({ "Water seeps slowly through pipes, fences, ladders and other blocks with gaps.",
        "With false they are watertight." })
    @Config.DefaultBoolean(true)
    public static volatile boolean leakyBlocks;

    private SwitchConfig() {}
}
