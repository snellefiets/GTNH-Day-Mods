package com.snellefiets.daylib.tickday;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daylib.DayLib;

/**
 * Also under Mod Options. Takes effect at once, without a restart. The category is saved in config/daylib.cfg, never
 * change its name.
 */
@Config(modid = DayLib.MOD_ID, category = "tickbreak")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class TickDayConfig {

    @Config.Comment("Show the time until the next Tick Day below the lines at the top left. Needs InGame Info XML.")
    @Config.DefaultBoolean(true)
    public static boolean showCountdown;

    @Config.Comment("Warn everybody in the chat 30 seconds before a Tick Day. On a server its own setting counts.")
    @Config.DefaultBoolean(true)
    public static boolean announce;

    @Config.Comment("Show in the chat what the mods have done on a Tick Day. On a server its own setting counts.")
    @Config.DefaultBoolean(true)
    public static boolean showResults;

    private TickDayConfig() {}
}
