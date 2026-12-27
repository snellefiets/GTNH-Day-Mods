package com.snellefiets.daylift;

/** Without the game nobody loads the config, then every value would be 0. */
public final class DefaultConfig {

    private DefaultConfig() {}

    public static void set() {
        DayLiftConfig.Column.minRails = 2;
        DayLiftConfig.Column.maxRails = 64;
        DayLiftConfig.Ride.blocksPerSecond = 8.6;
        DayLiftConfig.Ride.steamLitersPerSecond = 80;
        DayLiftConfig.Ride.snapBlocks = 2.0;
        DayLiftConfig.Ride.sinkBlocksPerSecond = 2.0;
        DayLiftConfig.Ride.cornerSeconds = 0.4;
        DayLiftConfig.Ride.turnView = true;
    }
}
