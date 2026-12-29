package com.snellefiets.daywaterflows.flow;

import java.util.function.UnaryOperator;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.snellefiets.daywaterflows.config.SwitchConfig;

/**
 * Stops everything or a single liquid, just as it stands. It is switched for the open world, from the screen or by the
 * command. If none is open, it counts as the preset for new ones. What holds in the current tick stands here.
 * <p>
 * Only what the mod does on its own asks the switch. What answers an event asks only the list. Otherwise Minecraft
 * would take over again there, and partial blocks would dissolve.
 */
public final class FlowSwitches {

    /** One bit per liquid, at the place of its number. */
    private int running;
    private boolean isSeeping;

    FlowSwitches() {
        refresh();
    }

    /**
     * Once at the start of every tick. That way a tick never sees two different states, although the screen runs in
     * another thread.
     *
     * @return {@code true} if something else is running now than before
     */
    public boolean refresh() {
        int before = running;
        running = 0;
        WorldFlowSettings current = current();
        if (!current.paused) {
            for (FlowingLiquid liquid : FlowingLiquids.all()) {
                running |= current.flows(liquid) ? 1 << liquid.index : 0;
            }
        }
        WorldFlowState state = worldState();
        isSeeping = SwitchConfig.leakyBlocks && state != null && state.maySeep();
        return running != before;
    }

    public boolean isRunning(FlowingLiquid liquid) {
        return (running & 1 << liquid.index) != 0;
    }

    /** Does water get through blocks with gaps right now? */
    public boolean isSeeping() {
        return isSeeping;
    }

    /** Also if nothing is on the list at all. */
    public boolean isAllStopped() {
        return running == 0;
    }

    /** Marks the chunk ready for everything that is running right now. */
    void markReady(ChunkData data) {
        data.markReady(running);
    }

    /** Is sealing still missing here for something that is running? */
    public boolean isMissingIn(ChunkData data) {
        return (running & ~data.readyLiquids()) != 0;
    }

    /** May something flow here right now? */
    public boolean flowsIn(ChunkData data) {
        return (running & data.readyLiquids()) != 0;
    }

    // Switching -------------------------------------------------------------------------------

    /** {@code null} as long as no world is open, and on a foreign server. */
    public static WorldFlowState worldState() {
        return LiquidFlow.state();
    }

    /** What holds right now. If nobody has chosen in the open world yet, everything stands still in your own game. */
    public static WorldFlowSettings current() {
        WorldFlowState state = worldState();
        WorldFlowSettings chosen = state == null ? null : state.settings();
        if (chosen != null) {
            return chosen;
        }
        WorldFlowSettings preset = WorldFlowSettings.preset();
        return state != null && state.waitsForChoice() ? preset.withMainSwitch(true) : preset;
    }

    public static boolean isPaused() {
        return current().paused;
    }

    /** How its own switch is set. The main switch changes nothing about that. */
    public static boolean isSwitchedOn(FlowingLiquid liquid) {
        return current().flows(liquid);
    }

    /** Applies from the next tick. With that the choice for the open world is made. */
    public static synchronized void set(UnaryOperator<WorldFlowSettings> change) {
        WorldFlowSettings changed = change.apply(current());
        WorldFlowState state = worldState();
        if (state == null) {
            changed.saveAsPreset();
        } else {
            state.choose(changed);
        }
    }

    public static void setMainSwitch(boolean paused) {
        set(previous -> previous.withMainSwitch(paused));
    }

    public static void set(FlowingLiquid liquid, boolean on) {
        set(previous -> previous.with(liquid, on));
    }

    /** Applies to all worlds and is in the config file at once. */
    public static synchronized void set(ExtraFeature feature, boolean on) {
        feature.set(on);
        WorldFlowState state = worldState();
        if (feature == ExtraFeature.LEAKY_BLOCKS && on && state != null) {
            // Whoever switches it on does not have to be asked anymore
            state.allowSeeping();
        }
        ConfigurationManager.save(SwitchConfig.class);
    }
}
