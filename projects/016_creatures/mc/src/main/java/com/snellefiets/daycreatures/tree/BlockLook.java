package com.snellefiets.daycreatures.tree;

/** All an animal needs to know about the blocks around it. Behind an interface, so trees can be drawn in a test. */
public interface BlockLook {

    /** The lowest block of any world. */
    int BOTTOM = -64;
    /** Its highest block. */
    int TOP = 319;
    /** Said instead of a height if there is none. */
    int NOWHERE = BOTTOM - 1;

    enum Kind {

        /** Air, grass, flowers, vines, snow layers: nothing in the way. */
        FREE,
        LEAVES,
        /** Logs and branches of any mod. Planks are {@link #SOLID}. */
        WOOD,
        /** Natural ground: grass, dirt, sand, clay. */
        SOIL,
        /** Natural ground that carries nobody: mud and quicksand. */
        SOFT,
        SOLID,
        LIQUID,
        /** Not loaded or outside the world. */
        UNKNOWN;

        /** An animal in a tree gets through here. */
        public boolean passable() {
            return this == FREE || this == LEAVES;
        }

        /** Nobody stands on it, as far as one knows. */
        public boolean givesWay() {
            return swallows() || this == UNKNOWN;
        }

        /** Whoever gets in there has to get out again. */
        public boolean swallows() {
            return this == LIQUID || this == SOFT;
        }

        /** Nothing but tree and air. */
        public boolean partOfTree() {
            return this == FREE || this == LEAVES || this == WOOD;
        }
    }

    Kind kind(int x, int y, int z);

    /** Height of the highest block in this column that is not free, or NOWHERE if there is none or not loaded. */
    int top(int x, int z);

    /** Loaded, and creatures move there. */
    boolean loaded(int x, int z);

    /** A block of ground with grass on it. */
    boolean isGrass(int x, int y, int z);
}
