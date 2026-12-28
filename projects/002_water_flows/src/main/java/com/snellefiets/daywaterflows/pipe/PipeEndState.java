package com.snellefiets.daywaterflows.pipe;

/** What intake or outlet is doing right now, or what the problem is. */
public enum PipeEndState {

    OFF("off", false),
    NOT_POSSIBLE("not_possible", true),
    NOT_LOADED("not_loaded", true),
    NO_PIPE("no_pipe", true),
    NO_UNIT("no_unit", true),
    PIPES_FULL("pipes_full", false),
    UNIT_OFF("unit_off", false),
    NO_STEAM("no_steam", false),
    SOURCE_EMPTY("source_empty", false),
    WAITING("waiting", false),
    FULL("full", false),
    RUNNING("running", false);

    /** Part of the key in en_US.lang. */
    public final String name;
    /** Does the player have to rebuild something? */
    public final boolean builtWrong;

    PipeEndState(String name, boolean builtWrong) {
        this.name = name;
        this.builtWrong = builtWrong;
    }
}
