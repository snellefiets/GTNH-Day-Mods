package com.snellefiets.daywaterflows.leveling;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.snellefiets.daywaterflows.compat.BubbleColumns;
import com.snellefiets.daywaterflows.config.ControlTickerConfig;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.flow.NearAndFar;

/**
 * Keeps checking that all is well, one column after the other. What could flow but was not triggered by anyone wakes
 * up, and the topmost block levels out the water. Near the players and far away each have a runner of their own.
 */
public final class ControlTicker {

    private static final int NO_LIQUID = -1;

    private final LiquidFlow flow;
    /** Is something still standing still in this chunk that would run otherwise? */
    private final Predicate<ChunkData> isHeldBack;
    private LevelingRule levelingRule;
    private HigherWaterRule higherWaterRule;
    private final ColumnRunner nearRunner;
    private final ColumnRunner farRunner;
    /** If another mod writes water into a dry chunk without reporting it, only this one finds it. */
    private final ColumnRunner dryRunner;
    private final RunnerBudget budget = new RunnerBudget();
    /** The last pass was this many ticks ago. */
    private int sinceNear;
    private int sinceFar;

    public ControlTicker(LiquidFlow flow, Predicate<ChunkData> isHeldBack) {
        this.flow = flow;
        this.isHeldBack = isHeldBack;
        nearRunner = ColumnRunner.forWet(this::check, flow.clock::isUp);
        farRunner = ColumnRunner.forWet(this::check, flow.clock::isUp);
        dryRunner = ColumnRunner.forDry(this::check, flow.clock::isUp);
    }

    /** Comes before the two others in every tick. The settings may have changed since the last one. */
    public void tick() {
        levelingRule = new LevelingRule(flow.rules, ControlTickerConfig.range, ControlTickerConfig.minDifference);
        higherWaterRule = new HigherWaterRule(
            flow.rules,
            ControlTickerConfig.followRange,
            ControlTickerConfig.minDifference);
        sinceNear++;
        sinceFar++;
    }

    /** As many columns per player as are set, and one in dry chunks. */
    public void checkNear() {
        List<ChunkData> near = flow.nearAndFar.near();
        if (ControlTickerConfig.nearRunners == 0 || sinceNear < ControlTickerConfig.nearInterval || near.isEmpty()) {
            return;
        }
        sinceNear = 0;
        int ofPlayer = NearAndFar.perPlayer();
        nearRunner.run(near, this::isNear, budget.next(ControlTickerConfig.nearRunners, near.size(), ofPlayer));
        dryRunner.run(near, this::isNear, RunnerBudget.dry(near.size(), ofPlayer));
    }

    /** As many columns as are set, for all far chunks together. */
    public void checkFar() {
        if (ControlTickerConfig.farRunners > 0 && sinceFar >= ControlTickerConfig.farInterval) {
            sinceFar = 0;
            farRunner.run(flow.loaded.all(), this::isFar, ControlTickerConfig.farRunners * ColumnRunner.WET);
        }
    }

    private boolean isNear(ChunkData data) {
        return mayVisit(data) && flow.nearAndFar.isNear(data);
    }

    private boolean isFar(ChunkData data) {
        return data.chunk != null && mayVisit(data) && !flow.nearAndFar.isNear(data);
    }

    private boolean mayVisit(ChunkData data) {
        return flow.switches.flowsIn(data) && !isHeldBack.test(data);
    }

    /** One column from top to bottom. */
    private boolean check(ChunkData data, int inChunkX, int inChunkZ) {
        int x = (data.chunk.xPosition << 4) + inChunkX;
        int z = (data.chunk.zPosition << 4) + inChunkZ;
        int top = NO_LIQUID;
        ExtendedBlockStorage[] sections = data.chunk.getBlockStorageArray();
        for (int number = sections.length - 1; number >= 0; number--) {
            if (sections[number] != null && !sections[number].isEmpty()) {
                top = Math.max(top, check(sections[number], x, z));
            }
        }
        if (top == NO_LIQUID) {
            return false;
        }
        FlowWorld surface = flow.view(flow.liquidAt(x, top, z));
        levelingRule.levelOut(surface, x, top, z);
        higherWaterRule.fetch(surface, x, top, z);
        return true;
    }

    /** @return the height of the topmost liquid. What stands still is like stone here */
    private int check(ExtendedBlockStorage section, int x, int z) {
        int top = NO_LIQUID;
        for (int y = section.getYLocation() + 15; y >= section.getYLocation(); y--) {
            Block block = section.getBlockByExtId(x & 15, y & 15, z & 15);
            if (BubbleColumns.isColumn(block)) {
                BubbleColumns.convert(flow, x, y, z);
                block = section.getBlockByExtId(x & 15, y & 15, z & 15);
            }
            FlowingLiquid liquid = FlowingLiquids.of(block);
            if (liquid != null && flow.switches.isRunning(liquid)) {
                flow.waker.wakeForgotten(x, y, z);
                top = Math.max(top, y);
            }
        }
        return top;
    }
}
