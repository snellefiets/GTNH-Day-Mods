package com.snellefiets.daywaterflows.leveling;

import java.util.function.BooleanSupplier;

/** Goes once through all blocks around a spot, in as many pieces as it takes. */
final class AreaWalk {

    interface Visitor {

        void visit(int x, int y, int z);
    }

    private int fromX;
    private int fromY;
    private int fromZ;
    /** Of the whole area, in blocks. */
    private int edge;
    private int next;

    /** What was left of the area before is not worth it anymore. */
    void begin(int middleX, int middleY, int middleZ, int radius) {
        fromX = middleX - radius;
        fromY = middleY - radius;
        fromZ = middleZ - radius;
        edge = 2 * radius + 1;
        next = 0;
    }

    boolean isDone() {
        return next == edge * edge * edge;
    }

    /** From bottom to top, until it is done or the time is up. */
    void goOn(BooleanSupplier isTimeUp, Visitor visitor) {
        while (!isDone() && !isTimeUp.getAsBoolean()) {
            int spot = next++;
            int layer = spot / edge;
            visitor.visit(fromX + spot % edge, fromY + layer / edge, fromZ + layer % edge);
        }
    }
}
