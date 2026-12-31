package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Category "homes" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "homes")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class HomesConfig {

    @Config.Comment({ "How many minutes in total you have to spend in one place until it counts as your home.",
        "Curious animals visit your homes, up to three per player. Only places in the Overworld count." })
    @Config.DefaultInt(30)
    @Config.RangeInt(min = 1, max = 600)
    public static int minutes;

    private HomesConfig() {}
}
