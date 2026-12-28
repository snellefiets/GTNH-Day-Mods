package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "sealing" in config/daywaterflows.cfg. */
@Config(modid = DayWaterFlows.MOD_ID, category = "sealing")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class SealingConfig {

    @Config.Comment({
        "Height of the sea level. From 5 blocks below it stone is used for sealing, above that sandstone or dirt.",
        "Every chunk is sealed by itself when it first loads with this mod. Later only /water seal and \"Seal leaks first\" place blocks." })
    @Config.DefaultInt(63)
    @Config.RangeInt(min = 0, max = 255)
    @Config.RequiresMcRestart
    public static int seaLevel;

    @Config.Comment("A chunk is sealed only after this many rings of chunks around it are fully generated. Large structures from other mods often reach two chunks far. With a very small render distance, 1 helps.")
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 1, max = 4)
    @Config.RequiresMcRestart
    public static int rings;

    private SealingConfig() {}
}
