package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "crow" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "crow")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class CrowConfig {

    @Config.Comment({ "How many wild crows may be around one player at most. 0 = no new ones come.",
        "Those with a name tag do not count. They take no room away from any other animal." })
    @Config.DefaultInt(3)
    @Config.RangeInt(min = 0, max = 32)
    public static int maxNearby;

    @Config.Comment("How many crows travel and sit together at most.")
    @Config.DefaultInt(3)
    @Config.RangeInt(min = 1, max = 16)
    public static int maxTogether;

    @Config.Comment("Crows this close to each other count as together, in blocks.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 4, max = 32)
    public static int distance;

    private CrowConfig() {}
}
