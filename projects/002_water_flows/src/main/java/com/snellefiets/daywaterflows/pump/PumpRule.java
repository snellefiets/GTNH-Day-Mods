package com.snellefiets.daywaterflows.pump;

/**
 * Keeps the books on one pump. In one round it goes through all blocks of its area, often thousands in one tick, and
 * switches itself off when none of them yields anything anymore. Does not know Minecraft.
 */
final class PumpRule {

    /**
     * A round comes every 200 ticks, switching off happens every 100. After two times a whole one was surely among
     * them.
     */
    private static final int ROUNDS_WITHOUT_BUCKET = 2;

    /** Since the last switching off. */
    private boolean gotBucket;
    private boolean aborted;
    private int futileRounds;

    /** This many partial blocks already had their turn in the last rounds. */
    private int skipped;
    /** In this tick. */
    private int asked;
    private int checked;

    /**
     * The pump asks for a partial block. If there is enough right around it, the block is full afterwards.
     *
     * @param inPipe below its pipe it also asks whether it goes deeper. A no would mean there that it is done
     * @param max    of so many blocks per tick it looks at what is around them
     * @return whether the pump may have it
     */
    boolean fillUp(FilledBlock block, boolean inPipe, int max) {
        if (!inPipe && !takesTurn(max)) {
            return false;
        }
        if (!block.fillUp()) {
            return inPipe;
        }
        gotBucket();
        return true;
    }

    /** Fills up the block the pump is asking for right now. */
    interface FilledBlock {

        /** @return {@code false} if there is too little around it. Then nothing has moved */
        boolean fillUp();
    }

    /**
     * Counts this partial block. If there are too many for one tick, the others have their turn in the next round.
     *
     * @return whether it is this one's turn
     */
    boolean takesTurn(int max) {
        asked++;
        if (asked <= skipped) {
            return false;
        }
        if (checked >= max) {
            aborted = true;
            return false;
        }
        checked++;
        return true;
    }

    /** The pump gets a full block. */
    void gotBucket() {
        gotBucket = true;
        skipped = 0;
        asked = 0;
        checked = 0;
    }

    void tickEnd() {
        if (asked > 0) {
            // If the round got to the end, the next one begins at the front again
            skipped = asked > skipped + checked ? skipped + checked : 0;
        }
        asked = 0;
        checked = 0;
    }

    /**
     * The pump has switched itself off because it does not go deeper. Afterwards the next round counts.
     *
     * @return whether it should keep running
     */
    boolean switchedOff() {
        futileRounds = gotBucket || aborted ? 0 : futileRounds + 1;
        gotBucket = false;
        aborted = false;
        return futileRounds < ROUNDS_WITHOUT_BUCKET;
    }
}
