package com.snellefiets.daywaterflows.flow;

/** Liquids and chunks for tests in other packages. */
public final class FlowFixtures {

    private FlowFixtures() {}

    /** Has no blocks. */
    public static FlowingLiquid liquid(int index, String name, boolean needsSeal) {
        return new FlowingLiquid(index, name, null, null, () -> 5, needsSeal);
    }

    /** From now on exactly these are on the list. */
    public static void setLiquids(FlowingLiquid... liquids) {
        FlowingLiquids.set(liquids);
    }

    /** Everything may flow here. */
    public static ChunkData ready() {
        ChunkData data = new ChunkData();
        data.markReady();
        return data;
    }

    public static ChunkData ready(FlowingLiquid onlyThis) {
        ChunkData data = new ChunkData();
        data.markReady(1 << onlyThis.index);
        return data;
    }

    public static ChunkData savedAndLoaded(ChunkData data) {
        return new ChunkDataReader(ChunkDataFile.write(data)).data;
    }
}
