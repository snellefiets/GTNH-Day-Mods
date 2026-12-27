package com.snellefiets.daylib.tickbreak;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daylib.DayLib;

/** Category "tickbreak" in config/daylib.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayLib.MOD_ID, category = "tickbreak")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class TickbreakConfig {

    @Config.Comment({ "The window stays at least this many seconds, even if everything is done sooner.",
        "With 0 it disappears as soon as everything is done." })
    @Config.DefaultDouble(2.0)
    @Config.RangeDouble(min = 0, max = 10)
    public static double windowSeconds;

    @Config.Comment("Show the time until the next Tickbreak below the lines at the top left. Needs InGame Info XML.")
    @Config.DefaultBoolean(true)
    public static boolean showCountdown;

    @Config.Comment("Warn everybody in the chat 30 seconds before a Tickbreak. On a server its own setting counts.")
    @Config.DefaultBoolean(true)
    public static boolean announce;

    private TickbreakConfig() {}
}
