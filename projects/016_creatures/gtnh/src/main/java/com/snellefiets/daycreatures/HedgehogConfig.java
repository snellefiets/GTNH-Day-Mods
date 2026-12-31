package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "hedgehog" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "hedgehog")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class HedgehogConfig {

    @Config.Comment({
        "How many wild hedgehogs may live around you at most, usually there is one or none. 0 = no new ones appear.",
        "They sleep during the day and take no room away from any other animal." })
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 0, max = 8)
    public static int maxAround;

    private HedgehogConfig() {}
}
