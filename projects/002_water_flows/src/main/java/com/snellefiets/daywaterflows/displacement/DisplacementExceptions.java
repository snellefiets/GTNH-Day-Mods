package com.snellefiets.daywaterflows.displacement;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.snellefiets.daywaterflows.config.DisplacementConfig;
import com.snellefiets.daywaterflows.flow.CallStack;

/** For whom something else applies in displacement than for all others. */
final class DisplacementExceptions {

    /**
     * The multifarm from Forestry puts a whole block into a ditch again as soon as a crop has drunk from it. What is
     * still in there would run over beside the field every time. This is no default in the config, because a file that
     * already exists keeps its old list.
     */
    private static final String MULTIFARM = "forestry.farming.logic.FarmLogicWatered";

    private static final Set<String> NAMES = new HashSet<>(Arrays.asList(DisplacementConfig.exceptions));

    static {
        NAMES.add(MULTIFARM);
    }

    private static final Set<String> ONLY_DISPLACING = new HashSet<>(Arrays.asList(DisplacementConfig.onlyDisplacing));

    private DisplacementExceptions() {}

    /** Who may delete liquid, such as a sponge or the multifarm, or keeps it and puts it back later. */
    static boolean isExempt() {
        return CallStack.contains(NAMES);
    }

    /** Who turns a full block into air without taking it: it only needs the room, for example for a pipe. */
    static boolean onlyDisplaces() {
        return CallStack.contains(ONLY_DISPLACING);
    }
}
