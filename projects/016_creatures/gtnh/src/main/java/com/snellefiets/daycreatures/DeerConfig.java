package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "deer" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "deer")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class DeerConfig {

    @Config.Comment({
        "How many wild deer may live around you at most, usually there are two or three together. 0 = no new ones appear.",
        "They take no room away from any other animal." })
    @Config.DefaultInt(4)
    @Config.RangeInt(min = 0, max = 12)
    public static int maxAround;

    private DeerConfig() {}
}
