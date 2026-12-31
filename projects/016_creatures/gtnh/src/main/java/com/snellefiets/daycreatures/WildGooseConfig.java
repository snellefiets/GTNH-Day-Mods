package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "wildGoose" in config/daycreatures.cfg, also under Mod Options. Takes effect at once. */
@Config(modid = DayCreatures.MOD_ID, category = "wildGoose")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class WildGooseConfig {

    @Config.Comment({
        "How many days pass on average until wild geese fly over again, high up and only by day. 0 = never.",
        "They never land." })
    @Config.DefaultInt(3)
    @Config.RangeInt(min = 0, max = 100)
    public static int daysBetweenFlocks;

    private WildGooseConfig() {}
}
