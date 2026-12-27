package com.snellefiets.daytoolstation.client;

import java.util.List;

/** What the material is called in the tooltip. Leather, wood or flint are used for repairing too. */
enum MaterialWord {

    INGOT(""),
    PIECE(".piece");

    private static final String INGOT_PREFIX = "ingot";

    /** Added to the language key. */
    final String suffix;

    MaterialWord(String suffix) {
        this.suffix = suffix;
    }

    /** @param oreNames for each filled slot its names in the ore dictionary */
    static MaterialWord of(List<List<String>> oreNames) {
        return oreNames.stream()
            .allMatch(MaterialWord::isIngot) ? INGOT : PIECE;
    }

    private static boolean isIngot(List<String> oreNames) {
        return oreNames.stream()
            .anyMatch(name -> name.startsWith(INGOT_PREFIX));
    }
}
