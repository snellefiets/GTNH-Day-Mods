package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "blueTit" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "blueTit")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class BlueTitConfig {

    @Config.Comment({ "How many wild blue tits may be around one player at most. 0 = no new ones come.",
        "Those with a name tag do not count. They take no room away from any other animal." })
    @Config.DefaultInt(3)
    @Config.RangeInt(min = 0, max = 32)
    public static int maxNearby;

    @Config.Comment("How many blue tits travel and sit together at most.")
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 1, max = 16)
    public static int maxTogether;

    @Config.Comment("Blue tits this close to each other count as together, in blocks.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 4, max = 32)
    public static int distance;

    private BlueTitConfig() {}
}
