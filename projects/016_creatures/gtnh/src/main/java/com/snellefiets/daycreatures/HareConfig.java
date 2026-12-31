package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "hare" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "hare")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class HareConfig {

    @Config.Comment({
        "How many wild hares may live around you at most, usually there are fewer. 0 = no new ones appear.",
        "Those with a name tag do not count. They take no room away from any other animal." })
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 0, max = 32)
    public static int maxAround;

    private HareConfig() {}
}
