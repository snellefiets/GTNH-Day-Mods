package com.snellefiets.dayioplug;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

/**
 * Values from config/dayioplug.cfg, one class per section. The German names of the categories and the entries are in
 * the config files of the players and have to stay.
 */
public final class DayIoPlugConfig {

    private DayIoPlugConfig() {}

    static void register() throws ConfigException {
        ConfigurationManager.registerConfig(Devices.class);
        ConfigurationManager.registerConfig(Transport.class);
        ConfigurationManager.registerConfig(BrickedBlastFurnace.class);
    }

    @Config(modid = DayIoPlug.MOD_ID, category = "geraete")
    public static final class Devices {

        @Config.Comment("Maximum time per tick for checking a machine that is not known yet, in milliseconds.")
        @Config.DefaultInt(2)
        @Config.RangeInt(min = 1, max = 50)
        @Config.Name("pruefMillisProTick")
        public static int checkMillisPerTick;

        private Devices() {}
    }

    @Config(modid = DayIoPlug.MOD_ID, category = "transport")
    public static final class Transport {

        @Config.Comment("A plug set to Output pushes items into the pipe every this many ticks. 20 ticks are one second.")
        @Config.DefaultInt(20)
        @Config.RangeInt(min = 1, max = 1200)
        public static int outputTicks;

        @Config.Comment("How many items it pushes at once, but never more than one stack.")
        @Config.DefaultInt(64)
        @Config.RangeInt(min = 1, max = 64)
        public static int outputItems;

        private Transport() {}
    }

    @Config(modid = DayIoPlug.MOD_ID, category = "bbf")
    public static final class BrickedBlastFurnace {

        @Config.Comment("Does the plug work on the Bricked Blast Furnace? GTNH leaves it without connections on purpose.")
        @Config.DefaultBoolean(true)
        @Config.RequiresMcRestart
        @Config.Name("anschluss")
        public static boolean connectable;

        private BrickedBlastFurnace() {}
    }
}
