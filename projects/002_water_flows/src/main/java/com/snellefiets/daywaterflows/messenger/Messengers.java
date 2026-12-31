package com.snellefiets.daywaterflows.messenger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import com.snellefiets.daywaterflows.config.MessengerConfig;
import com.snellefiets.daywaterflows.flow.FlowRules;

/** Sends out messengers now and then, always a group together, and lets them get on a bit in every tick. */
public final class Messengers {

    /** Every second one takes the lowest of this many starts. So the water comes first to where it is missing most. */
    private static final int LARGE_CHOICE = 64;
    /** A messenger gets on by at least this many pieces of work per tick, if there is time. */
    private static final int PIECES_PER_TICK = 512;
    /** Then it is the turn of the next one. */
    private static final int PIECES_IN_A_ROW = 64;
    /** Moving water costs about as much as this many pieces of the way. */
    private static final int COST_OF_SHARING = 16;

    private final IStarts starts;
    private final FlowRules flowRules;
    private final List<Messenger> underway = new ArrayList<>();
    private int turn;
    /** The last ones set off this many ticks ago. */
    private int since;
    /** The number of the next one, to send every second one to a low place. */
    private int number;
    private int interval;
    private boolean hasGroupFound;
    private long sent;
    private long found;

    public Messengers(IStarts starts, FlowRules flowRules) {
        this.starts = starts;
        this.flowRules = flowRules;
    }

    public void tick(BooleanSupplier timeUp) {
        if (!MessengerConfig.enabled) {
            callBack();
            return;
        }
        since++;
        if (underway.isEmpty() && since >= currentInterval()) {
            setOff();
        }
        if (!underway.isEmpty()) {
            work(timeUp);
        }
    }

    private int currentInterval() {
        return hasGroupFound ? MessengerConfig.intervalAfterFind : MessengerConfig.interval;
    }

    private void setOff() {
        interval = currentInterval();
        since = 0;
        turn = 0;
        hasGroupFound = false;
        starts.refresh();
        Orders orders = Orders.current(flowRules);
        for (int i = 0; i < MessengerConfig.count; i++) {
            underway.add(new Messenger(starts, orders, number++ % 2 == 0 ? 1 : LARGE_CHOICE));
        }
    }

    private void work(BooleanSupplier timeUp) {
        long effort = (long) underway.size() * piecesPerTick();
        while (!underway.isEmpty() && effort > 0 && !timeUp.getAsBoolean()) {
            turn %= underway.size();
            Messenger messenger = underway.get(turn);
            effort -= messenger.isSharing() ? COST_OF_SHARING : PIECES_IN_A_ROW;
            if (!goOn(messenger)) {
                underway.remove(turn);
                count(messenger);
            } else if (!messenger.isSharing()) {
                // Whoever shares goes on until it is done. With many rings each of them needs a lot of memory
                turn++;
            }
        }
    }

    /** So that they are back well before the next ones are to set off. */
    private int piecesPerTick() {
        return Math.max(PIECES_PER_TICK, 2 * MessengerConfig.distance / interval);
    }

    /** Sharing takes long, so there is only one pair of blocks at a time. */
    private static boolean goOn(Messenger messenger) {
        for (int piece = 0; piece < PIECES_IN_A_ROW && !messenger.isSharing(); piece++) {
            if (!messenger.goOn()) {
                return false;
            }
        }
        return !messenger.isSharing() || messenger.goOn();
    }

    private void count(Messenger messenger) {
        if (messenger.hasStart()) {
            sent++;
        }
        if (messenger.moved() > 0) {
            found++;
            hasGroupFound = true;
        }
    }

    /** Nobody is underway anymore. What they have moved so far stays. */
    public void callBack() {
        underway.clear();
    }

    /** This many came back since the world was opened. Whoever found nothing that is not full does not count. */
    public long sent() {
        return sent;
    }

    /** This many of them brought water. */
    public long found() {
        return found;
    }
}
