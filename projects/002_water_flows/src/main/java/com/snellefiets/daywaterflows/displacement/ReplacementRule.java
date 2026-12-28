package com.snellefiets.daywaterflows.displacement;

import com.snellefiets.daywaterflows.flow.IRuleWorld;

/** What becomes of the contents when someone else changes a block of liquid. Does not know Minecraft. */
final class ReplacementRule {

    /** What stands there now. */
    enum NewBlock {
        SAME_LIQUID,
        AIR,
        /** Ice that has formed by itself. */
        FROZEN,
        FIRE,
        OTHER
    }

    /** Whoever has changed the block. Some answers take long, so each question is only asked if it matters. */
    interface IChanger {

        /** Turns a full block into air without taking it, for example to place a pipe there. */
        boolean onlyNeedsRoom();

        /**
         * A partial block has become air.
         *
         * @return whether these steps are in the tank of the changer now
         */
        boolean collects(int steps);

        /** May delete liquid. */
        boolean isExempt();
    }

    private ReplacementRule() {}

    /**
     * This many steps have lost their place.
     *
     * @param after steps that stand there now, only matters for {@link NewBlock#SAME_LIQUID}
     */
    static int displaced(int before, NewBlock newBlock, int after) {
        return switch (newBlock) {
            // Whoever places a full block brings its 8 steps along. Then all of the old contents have to give way
            case SAME_LIQUID -> after == IRuleWorld.FULL && before < after ? before : Math.max(0, before - after);
            // A full block of water is a block of ice, thawing gives it back
            case FROZEN -> before == IRuleWorld.FULL ? 0 : before;
            case FIRE -> 0;
            default -> before;
        };
    }

    /** Is what was displaced gone for good? Otherwise it gives way. */
    static boolean isTaken(int before, NewBlock newBlock, IChanger changer) {
        boolean isTaken = newBlock == NewBlock.AIR
            && (before == IRuleWorld.FULL ? !changer.onlyNeedsRoom() : changer.collects(before));
        return isTaken || changer.isExempt();
    }
}
