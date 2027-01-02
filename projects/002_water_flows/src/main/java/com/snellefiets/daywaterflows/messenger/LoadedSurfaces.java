package com.snellefiets.daywaterflows.messenger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/** Random places in all loaded chunks in which the runners have seen liquid. */
public final class LoadedSurfaces implements IStarts {

    private static final int COLUMNS = 256;
    private static final int NO_LIQUID = -1;

    private final LiquidFlow flow;
    /** Is something still standing still in this chunk that would run otherwise? */
    private final Predicate<ChunkData> isHeldBack;
    private final List<ChunkData> wet = new ArrayList<>();

    public LoadedSurfaces(LiquidFlow flow, Predicate<ChunkData> isHeldBack) {
        this.flow = flow;
        this.isHeldBack = isHeldBack;
    }

    @Override
    public void refresh() {
        wet.clear();
        for (ChunkData data : flow.loaded.all()) {
            if (!data.columns.isDry() && flow.switches.flowsIn(data) && !isHeldBack.test(data)) {
                wet.add(data);
            }
        }
    }

    @Override
    public Start pick() {
        if (wet.isEmpty()) {
            return null;
        }
        ChunkData data = wet.get(flow.world.rand.nextInt(wet.size()));
        // Unloaded in the meantime
        return data.chunk == null ? null : topmost(data, flow.world.rand.nextInt(COLUMNS));
    }

    private Start topmost(ChunkData data, int column) {
        ExtendedBlockStorage[] sections = data.chunk.getBlockStorageArray();
        for (int number = sections.length - 1; number >= 0; number--) {
            ExtendedBlockStorage section = sections[number];
            int y = section == null || section.isEmpty() ? NO_LIQUID : topmost(section, column);
            if (y != NO_LIQUID) {
                return startAt(data.worldX(column), section.getYLocation() + y, data.worldZ(column));
            }
        }
        return null;
    }

    /** Counted from the bottom of the section. What stands still is like stone here. */
    private int topmost(ExtendedBlockStorage section, int column) {
        for (int y = 15; y >= 0; y--) {
            FlowingLiquid liquid = FlowingLiquids
                .of(section.getBlockByExtId(ChunkData.x(column), y, ChunkData.z(column)));
            if (liquid != null && flow.switches.isRunning(liquid)) {
                return y;
            }
        }
        return NO_LIQUID;
    }

    private Start startAt(int x, int y, int z) {
        FlowWorld view = flow.view(flow.liquidAt(x, y, z));
        int level = view.level(x, y, z);
        return level > 0 && level < IRuleWorld.FULL ? new Start(view, x, y, z) : null;
    }
}
