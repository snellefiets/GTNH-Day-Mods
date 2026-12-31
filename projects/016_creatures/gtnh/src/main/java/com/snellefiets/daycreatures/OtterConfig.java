package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "otter" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "otter")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class OtterConfig {

    @Config.Comment({
        "How many wild otters may live around you at most, only at rivers and lakes. 0 = no new ones appear.",
        "They take no room away from any other animal." })
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 0, max = 6)
    public static int maxAround;

    private OtterConfig() {}
}
