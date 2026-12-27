package com.snellefiets.dayhopperplus;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

/** Category "hopper" in config/dayhopperplus.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayHopperPlus.MOD_ID, category = "hopper")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class DayHopperPlusConfig {

    /** The normal hopper has this many, and a Hoppy can store at most this many. */
    @Config.Ignore
    public static final int MAX_SLOTS = 5;

    @Config.Comment({ "How many slots every Hoppy has. The normal hopper has 5.",
        "Lowering it loses nothing: what is left in the other slots still leaves through the output." })
    @Config.DefaultInt(1)
    @Config.RangeInt(min = 1, max = MAX_SLOTS)
    public static int slots;

    private DayHopperPlusConfig() {}

    static void register() throws ConfigException {
        ConfigurationManager.registerConfig(DayHopperPlusConfig.class);
    }
}
