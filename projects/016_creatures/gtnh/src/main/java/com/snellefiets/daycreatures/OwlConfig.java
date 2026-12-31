package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "owl" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "owl")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class OwlConfig {

    @Config.Comment({
        "How many wild owls may live around you at most, usually there is one or none. 0 = no new ones appear.",
        "Owls hunt the mice of this mod at night and nobody else. They take no room away from any other animal." })
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 0, max = 8)
    public static int maxAround;

    private OwlConfig() {}
}
