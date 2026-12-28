package com.snellefiets.daywaterflows.displacement;

/** The 27 blocks around a place, one bit each. The place itself is in the middle. */
final class Surroundings {

    private static final int COUNT = 27;
    static final int MIDDLE = index(0, 0, 0);
    /** The order they are filled in: from the lowest layer up, in each one the middle, the four sides, the corners. */
    static final int[] IN_ORDER = inOrder();
    /** For each of them the ones that touch it with a face. */
    private static final int[] TOUCHING = touching();

    private Surroundings() {}

    private static int index(int dx, int dy, int dz) {
        return (dy + 1) * 9 + (dx + 1) * 3 + dz + 1;
    }

    /** -1, 0 or 1, counted from the middle. The same for the two others. */
    static int x(int index) {
        return index / 3 % 3 - 1;
    }

    static int y(int index) {
        return index / 9 - 1;
    }

    static int z(int index) {
        return index % 3 - 1;
    }

    private static int[] inOrder() {
        int[] all = new int[COUNT];
        int next = 0;
        for (int layer = 0; layer < COUNT; layer += 9) {
            for (int away = 0; away <= 2; away++) {
                for (int index = layer; index < layer + 9; index++) {
                    if (Math.abs(x(index)) + Math.abs(z(index)) == away) {
                        all[next++] = index;
                    }
                }
            }
        }
        return all;
    }

    private static int[] touching() {
        int[] all = new int[COUNT];
        for (int a = 0; a < COUNT; a++) {
            for (int b = 0; b < COUNT; b++) {
                if (Math.abs(x(a) - x(b)) + Math.abs(y(a) - y(b)) + Math.abs(z(a) - z(b)) == 1) {
                    all[a] |= 1 << b;
                }
            }
        }
        return all;
    }

    /**
     * Goes from the middle from face to face.
     *
     * @param free one bit per block through which it may go
     * @return one bit per block it reaches, also for the middle
     */
    static int reached(int free) {
        int reached = 1 << MIDDLE;
        int before;
        do {
            before = reached;
            for (int block : IN_ORDER) {
                if ((free & 1 << block) != 0 && (TOUCHING[block] & reached) != 0) {
                    reached |= 1 << block;
                }
            }
        } while (reached != before);
        return reached;
    }
}
