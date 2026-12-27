package com.snellefiets.daylift;

import com.gtnewhorizon.gtnhlib.config.Config;

/**
 * Values from config/daylift.cfg. The classes are registered in preInit, see {@link CommonProxy}. What the client
 * calculates or shows by itself comes from the server, the player sees the same everywhere.
 */
public final class DayLiftConfig {

    private DayLiftConfig() {}

    @Config(modid = DayLift.MOD_ID, category = "saeule")
    public static final class Column {

        @Config.Name("mindestens")
        @Config.Comment("Minimum number of rails in a track.")
        @Config.DefaultInt(2)
        @Config.RangeInt(min = 2, max = 64)
        @Config.Sync
        public static int minRails;

        @Config.Name("hoechstens")
        @Config.Comment("Maximum number of rails per Steam Power Unit. All rails of the track count.")
        @Config.DefaultInt(64)
        @Config.RangeInt(min = 2, max = 255)
        @Config.Sync
        public static int maxRails;

        private Column() {}
    }

    @Config(modid = DayLift.MOD_ID, category = "fahrt")
    public static final class Ride {

        @Config.Name("bloeckeProSekunde")
        @Config.Comment("Speed in blocks per second. Normal walking is 4.3.")
        @Config.DefaultDouble(8.6)
        @Config.RangeDouble(min = 1, max = 20)
        public static double blocksPerSecond;

        @Config.Name("dampfLiterProSekunde")
        @Config.Comment("Steam use in L per second, rounded to multiples of 40 L. 0 means free.")
        @Config.DefaultInt(80)
        @Config.RangeInt(min = 0, max = 8000)
        public static int steamLitersPerSecond;

        @Config.Name("einrastenBloecke")
        @Config.Comment("When you let go, the platform rolls to a button or junction that is at most this many blocks away.")
        @Config.DefaultDouble(2.0)
        @Config.RangeDouble(min = 0, max = 8)
        @Config.Sync
        public static double snapBlocks;

        @Config.Name("absinkenBloeckeProSekunde")
        @Config.Comment("How fast the platform sinks or creeps to a stop without steam, in blocks per second.")
        @Config.DefaultDouble(2.0)
        @Config.RangeDouble(min = 0.5, max = 8.6)
        public static double sinkBlocksPerSecond;

        @Config.Comment("How long the platform takes to turn from one wall to the next, in seconds.")
        @Config.DefaultDouble(0.4)
        @Config.RangeDouble(min = 0.1, max = 0.5)
        public static double cornerSeconds;

        @Config.Comment("Turn your view along when the platform goes around a wall corner. Each player decides for themselves.")
        @Config.DefaultBoolean(true)
        public static boolean turnView;

        private Ride() {}
    }
}
