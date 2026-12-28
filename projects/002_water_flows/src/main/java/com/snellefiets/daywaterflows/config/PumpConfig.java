package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "pump" in config/daywaterflows.cfg. */
@Config(modid = DayWaterFlows.MOD_ID, category = "pump")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class PumpConfig {

    @Config.Comment({ "Machines that take whole blocks of liquid out of the world, one class per line.",
        "The mod gathers partial blocks into full ones for them." })
    @Config.DefaultStringList({ "gregtech.common.tileentities.machines.basic.MTEPump" })
    @Config.RequiresMcRestart
    public static String[] machines;

    @Config.Comment("How many partial blocks each pump may check per tick. The next round continues where this one stopped.")
    @Config.DefaultInt(1000)
    @Config.RangeInt(min = 10, max = 100000)
    public static int blocksPerTick;

    private PumpConfig() {}
}
