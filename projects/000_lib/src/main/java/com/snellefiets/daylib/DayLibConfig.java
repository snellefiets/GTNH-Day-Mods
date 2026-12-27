package com.snellefiets.daylib;

import com.gtnewhorizon.gtnhlib.config.Config;

/**
 * Values from config/daylib.cfg. The class is registered in preInit, see {@link CommonProxy}. The German names of the
 * category and the entries are in the config files of the players and have to stay.
 */
@Config(modid = DayLib.MOD_ID, category = "aggregat")
@Config.LangKey("config.daylib.powerunit")
public final class DayLibConfig {

    @Config.Comment("How much steam in L fits into one Steam Power Unit.")
    @Config.DefaultInt(2000)
    @Config.RangeInt(min = 100, max = 1_000_000)
    @Config.Name("tankLiter")
    @Config.LangKey("config.daylib.powerunit.tankliters")
    public static int tankLiters;

    @Config.Comment("The vent hisses once after this much used steam in L.")
    @Config.DefaultInt(400)
    @Config.RangeInt(min = 10, max = 1_000_000)
    @Config.Name("ablassLiter")
    @Config.LangKey("config.daylib.powerunit.ventliters")
    public static int ventLiters;

    @Config.Comment("Damage right in front of the vent on every hiss, in half hearts. 0 turns it off.")
    @Config.DefaultDouble(6.0)
    @Config.RangeDouble(min = 0, max = 100)
    @Config.Name("ablassSchaden")
    @Config.LangKey("config.daylib.powerunit.ventdamage")
    public static double ventDamage;

    private DayLibConfig() {}
}
