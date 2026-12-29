package com.snellefiets.daycraftingstation.storage;

/** What the player chooses at a station, each time one of the storages. */
public enum Choice {

    OPEN_TAB("tab"),
    MAIN_CHEST("main");

    /** This name is part of the saved world. */
    final String savedAs;

    Choice(String savedAs) {
        this.savedAs = savedAs;
    }
}
