package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "pipes" in config/daywaterflows.cfg. The pipes themselves are those of GregTech. */
@Config(modid = DayWaterFlows.MOD_ID, category = "pipes")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class PipeConfig {

    @Config.Comment({ "Fluid intake and outlet work once every this many ticks. 20 ticks are 1 second.",
        "Each time the intake takes in 1/8 block (125 L) for each steam unit attached to it." })
    @Config.DefaultInt(20)
    @Config.RangeInt(min = 1, max = 1200)
    public static int ticksPerStep;

    @Config.Comment("Steam in L for each 1/8 block that is taken in.")
    @Config.DefaultInt(16)
    @Config.RangeInt(min = 0, max = 1000)
    public static int steamPerStep;

    private PipeConfig() {}
}
