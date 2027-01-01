package com.snellefiets.dayblocklabels.label;

/** How a label is arranged on its face, whatever the face looks like. */
public final class Arrangement {

    /** 0 to 8, row by row from the top left to the bottom right. */
    final int position;
    /** This many items, 0 to 3. */
    final int items;
    /** 0 to 2 for S, M and L. */
    final int size;
    /** Quarter turns clockwise, 0 to 3. */
    final int rotation;

    public Arrangement(int position, int items, int size, int rotation) {
        this.position = position;
        this.items = items;
        this.size = size;
        this.rotation = rotation;
    }
}
