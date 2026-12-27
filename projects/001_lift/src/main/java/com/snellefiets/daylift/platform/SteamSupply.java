package com.snellefiets.daylift.platform;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylift.DayLiftConfig;
import com.snellefiets.daylift.ride.RideRules;

/** The steam for a ride. Works without a world. */
final class SteamSupply {

    /** Finds the power units at the track that can be asked right now. */
    private final Supplier<List<IPowerUnit>> search;
    private List<IPowerUnit> powerUnits = Collections.emptyList();
    /** It only goes on once there is enough for a second, otherwise it would jitter. */
    private boolean ranOut;

    SteamSupply(Supplier<List<IPowerUnit>> search) {
        this.search = search;
    }

    // region Paying

    /** Somebody has just checked that there is enough. */
    void startAnew() {
        powerUnits = search.get();
        ranOut = false;
    }

    /**
     * For one tick. Asks one power unit after the other. If none says yes, they are searched anew once.
     *
     * @return false if the steam has run out
     */
    boolean pay() {
        if (euPerTick() == 0 || anyDelivers()) return true;
        powerUnits = search.get();
        if (anyDelivers()) return true;
        ranOut = true;
        return false;
    }

    private boolean anyDelivers() {
        for (IPowerUnit unit : powerUnits) {
            if (unit.drawEU(euPerTick())) return true;
        }
        return false;
    }

    boolean hasRunOut() {
        return ranOut;
    }

    /** Every tick as long as somebody waits for steam. Finds newly added power units after one second at the latest. */
    void checkAgain(int tick) {
        if (tick % RideRules.TICKS_PER_SECOND == 0) powerUnits = search.get();
        if (available(powerUnits) >= euPerTick() * RideRules.TICKS_PER_SECOND) ranOut = false;
    }

    // endregion
    // region Amounts in EU

    private static long euPerTick() {
        return RideRules.euPerTick(DayLiftConfig.Ride.steamLitersPerSecond);
    }

    /** What all of them can give together. Only one pays per tick, so a small rest does not count. */
    static long available(List<IPowerUnit> powerUnits) {
        long perTick = Math.max(1, euPerTick());
        long available = 0;
        for (IPowerUnit unit : powerUnits) available += unit.availableEU() / perTick * perTick;
        return available;
    }

    static long neededFor(double length) {
        return RideRules.ticks(length, RideRules.perTick(DayLiftConfig.Ride.blocksPerSecond)) * euPerTick();
    }

    // endregion
}
