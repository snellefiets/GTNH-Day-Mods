package com.snellefiets.daywaterflows.flow;

/** What sealing has to say while it flows. It builds on this package, so the flowing only knows these questions. */
public interface ISealing {

    /** Nothing is being sealed. */
    ISealing NONE = new ISealing() {

        @Override
        public boolean holdsBack(FlowingLiquid liquid, ChunkData data) {
            return false;
        }

        @Override
        public boolean bordersOn(int x, int z) {
            return false;
        }

        @Override
        public void changed(ChunkData data, int spot) {
            // Nobody wants to know
        }
    };

    /** Is this liquid still standing still here? The chunk does not count as a wall for that. */
    boolean holdsBack(FlowingLiquid liquid, ChunkData data);

    /** Does this spot lie in the chunk that is being sealed right now, or right next to it? */
    boolean bordersOn(int x, int z);

    /** Something has changed next to this liquid, maybe in a piece that is already done. */
    void changed(ChunkData data, int spot);
}
