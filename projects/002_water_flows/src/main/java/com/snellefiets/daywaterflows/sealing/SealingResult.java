package com.snellefiets.daywaterflows.sealing;

/** What has come out of looking for leaks. */
public final class SealingResult {

    private static final boolean FIRST_LOOK = false;
    private static final boolean SECOND_LOOK = true;

    /** The second look at the ponds below the closed leaks. */
    public final boolean isSecondLook;
    public final int chunks;
    public final int blocks;
    /** Chunks around which not everything was loaded. */
    public final int missing;
    /** Leaks for which it would be too many blocks. The first one is here. */
    public final int tooWide;
    public final int x;
    public final int y;
    public final int z;

    private SealingResult(boolean isSecondLook, Counter counted) {
        this.isSecondLook = isSecondLook;
        chunks = counted.chunks;
        blocks = counted.blocks;
        missing = counted.missing;
        tooWide = counted.tooWide;
        x = counted.x;
        y = counted.y;
        z = counted.z;
    }

    /** Did it find anything at all? */
    boolean hasLeaks() {
        return blocks + tooWide > 0;
    }

    /** Counts along while the work is still going on. */
    static final class Counter {

        private int chunks;
        private int blocks;
        private int missing;
        private int tooWide;
        private int x;
        private int y;
        private int z;

        void addChunk() {
            chunks++;
        }

        void addBlocks(int placed) {
            blocks += placed;
        }

        void addMissing(int skipped) {
            missing += skipped;
        }

        void addTooWide(int leakX, int leakY, int leakZ) {
            if (tooWide++ == 0) {
                x = leakX;
                y = leakY;
                z = leakZ;
            }
        }

        SealingResult firstLook() {
            return new SealingResult(FIRST_LOOK, this);
        }

        SealingResult secondLook() {
            return new SealingResult(SECOND_LOOK, this);
        }
    }
}
