package com.snellefiets.daywaterflows.flow;

import java.util.ArrayList;
import java.util.List;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.snellefiets.daywaterflows.config.SwitchConfig;

/**
 * What should flow in a world. Screen and server run in different threads, so an object of this class never changes.
 * Every change makes a new one.
 */
public final class WorldFlowSettings {

    private static final boolean WITHOUT_RESEALING = false;

    public final boolean paused;
    /** Names. Also those that are not on the list right now. */
    private final String[] off;
    /** Reseal everything once before it flows. */
    public final boolean reseal;

    WorldFlowSettings(boolean paused, String[] off, boolean reseal) {
        this.paused = paused;
        this.off = off;
        this.reseal = reseal;
    }

    /** This is how it starts in a world in which nobody has chosen yet. */
    public static WorldFlowSettings preset() {
        return new WorldFlowSettings(SwitchConfig.paused, SwitchConfig.off, WITHOUT_RESEALING);
    }

    /** Is in the file at once afterwards. */
    void saveAsPreset() {
        SwitchConfig.paused = paused;
        SwitchConfig.off = off;
        ConfigurationManager.save(SwitchConfig.class);
    }

    String[] off() {
        return off.clone();
    }

    /** How its own switch is set. The main switch changes nothing about that. */
    public boolean flows(FlowingLiquid liquid) {
        for (String name : off) {
            if (isName(name, liquid)) {
                return false;
            }
        }
        return true;
    }

    public WorldFlowSettings withMainSwitch(boolean paused) {
        return new WorldFlowSettings(paused, off, reseal);
    }

    public WorldFlowSettings withResealing(boolean first) {
        return new WorldFlowSettings(paused, off, first);
    }

    /** Names that are not on the list right now stay remembered. */
    public WorldFlowSettings with(FlowingLiquid liquid, boolean on) {
        List<String> afterwards = new ArrayList<>();
        for (String name : off) {
            if (!isName(name, liquid)) {
                afterwards.add(name);
            }
        }
        if (!on) {
            afterwards.add(liquid.name);
        }
        return new WorldFlowSettings(paused, afterwards.toArray(new String[0]), reseal);
    }

    private static boolean isName(String name, FlowingLiquid liquid) {
        return liquid.name.equalsIgnoreCase(name.trim());
    }
}
