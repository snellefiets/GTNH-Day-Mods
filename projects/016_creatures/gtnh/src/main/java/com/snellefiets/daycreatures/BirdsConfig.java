package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "birds" in config/daycreatures.cfg, also under Mod Options. Only counts for the player who sets it. */
@Config(modid = DayCreatures.MOD_ID, category = "birds")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class BirdsConfig {

    @Config.Comment("How loud you hear the birds of this mod, their wings included, in percent. 0 = silent.")
    @Config.DefaultInt(100)
    @Config.RangeInt(min = 0, max = 100)
    public static int voices;

    private BirdsConfig() {}
}
