package com.snellefiets.daylift.ride;

import java.util.ArrayList;
import java.util.List;

/** Which changes of the keys the server has to hear of. Works without the game. */
public final class KeyReports {

    /** The server knows this already. */
    private PressedKeys held = PressedKeys.NONE;
    /** Pressed at some moment since the last tick, maybe already released again. */
    private int tappedForward;
    private int tappedSide;

    /** Right now these are down. Minecraft reports every single press, also those that piled up while the game hung. */
    public void tap(int forward, int side) {
        if (forward != 0) tappedForward = forward;
        if (side != 0) tappedSide = side;
    }

    public void forgetTaps() {
        tappedForward = 0;
        tappedSide = 0;
    }

    /** Nobody is riding anymore. */
    public void releaseAll() {
        forgetTaps();
        held = PressedKeys.NONE;
    }

    public PressedKeys held() {
        return held;
    }

    /**
     * Once per tick.
     *
     * @param now what is down at the end of the tick
     * @return what the server has to hear of now, one after the other
     */
    public List<PressedKeys> next(PressedKeys now) {
        List<PressedKeys> reports = new ArrayList<>();
        // Down and up again between two ticks: report both, otherwise the server never hears of it
        boolean missedForward = held.forward == 0 && now.forward == 0 && tappedForward != 0;
        boolean missedSide = held.side == 0 && now.side == 0 && tappedSide != 0;
        if (missedForward || missedSide) {
            int forward = missedForward ? tappedForward : now.forward;
            int side = missedSide ? tappedSide : now.side;
            report(new PressedKeys(forward, side, held.shift), reports);
        }
        report(now, reports);
        forgetTaps();
        return reports;
    }

    private void report(PressedKeys keys, List<PressedKeys> reports) {
        if (keys.equals(held)) return;
        held = keys;
        reports.add(keys);
    }
}
