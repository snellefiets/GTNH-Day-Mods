package com.snellefiets.daywaterflows.flow;

import java.util.ArrayList;
import java.util.List;

import com.snellefiets.daywaterflows.config.PerformanceConfig;

/** The rounds of all liquids. Which one starts changes in every tick, so none is always the last. */
public final class FlowRounds {

    private final LiquidFlow flow;
    private final FlowRound[] rounds;
    private int first;

    FlowRounds(LiquidFlow flow) {
        this.flow = flow;
        FlowingLiquid[] all = FlowingLiquids.all();
        rounds = new FlowRound[all.length];
        for (FlowingLiquid liquid : all) {
            rounds[liquid.index] = new FlowRound(
                liquid,
                (data, spot) -> calculate(flow.view(liquid), data, spot),
                flow.nearAndFar::isNear,
                data -> flow.sealing()
                    .holdsBack(liquid, data));
        }
    }

    /** An active block has its turn. */
    private void calculate(FlowWorld view, ChunkData data, int spot) {
        int x = data.worldX(spot);
        int y = ChunkData.y(spot);
        int z = data.worldZ(spot);
        view.calm(x, y, z);
        flow.rules.calculate(view, x, y, z);
        flow.seepage.seep(view, x, y, z);
    }

    void add(ChunkData data) {
        for (FlowRound round : rounds) {
            round.add(data);
        }
    }

    void forget(ChunkData gone) {
        for (FlowRound round : rounds) {
            round.forget(gone);
        }
    }

    void wake(FlowingLiquid liquid, ChunkData data, int spot) {
        rounds[liquid.index].wake(data, spot);
    }

    /** Once per tick, before anything is calculated. */
    public void tick() {
        flow.seepage.tick();
        for (FlowRound round : rounds) {
            round.tick();
        }
        first = (first + 1) % rounds.length;
    }

    public void calculateNear() {
        for (FlowRound round : inOrder()) {
            round.calculateNear(flow.clock);
        }
    }

    /** All liquids together get as many far blocks as are set. */
    public void calculateFar() {
        int remaining = PerformanceConfig.farBlocks;
        for (FlowRound round : inOrder()) {
            remaining = round.calculateFar(flow.clock, remaining);
        }
    }

    /** Only those that are not standing still. */
    private List<FlowRound> inOrder() {
        List<FlowRound> running = new ArrayList<>(rounds.length);
        for (int i = 0; i < rounds.length; i++) {
            FlowRound round = rounds[(first + i) % rounds.length];
            if (flow.switches.isRunning(round.liquid)) {
                running.add(round);
            }
        }
        return running;
    }
}
