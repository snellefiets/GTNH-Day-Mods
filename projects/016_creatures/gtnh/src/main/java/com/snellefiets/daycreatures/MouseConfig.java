package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "mouse" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "mouse")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class MouseConfig {

    @Config.Comment({
        "How many wild mice may live around you at most, usually there are fewer, and only those close by can be seen. 0 = no new ones appear.",
        "Those with a name tag do not count. They take no room away from any other animal." })
    @Config.DefaultInt(16)
    @Config.RangeInt(min = 0, max = 48)
    public static int maxAround;

    private MouseConfig() {}
}
