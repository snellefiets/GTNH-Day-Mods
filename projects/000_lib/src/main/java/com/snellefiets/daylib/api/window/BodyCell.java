package com.snellefiets.daylib.api.window;

/** Where in a window a slot of the player is shown. */
final class BodyCell {

    final BodyPart part;
    /** The number of the slot within its part. */
    final int index;

    BodyCell(BodyPart part, int index) {
        this.part = part;
        this.index = index;
    }
}
