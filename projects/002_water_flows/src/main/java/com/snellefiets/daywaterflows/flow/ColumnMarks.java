package com.snellefiets.daywaterflows.flow;

/** How far the control ticker has got in a chunk. */
public final class ColumnMarks {

    private static final int COLUMNS = 256;

    private static long visits;

    /** This is the column the control ticker looks into next. */
    private int column;
    /** This many columns in a row were dry while doing so. */
    private int dryColumns;
    /** Number of the last pass. A newly loaded chunk goes to the end of the line. */
    private long visit = ++visits;

    /** The chunk in which nobody has been for the longest time has the smallest number. */
    public long visit() {
        return visit;
    }

    /** z * 16 + x, counted in the chunk. */
    public int column() {
        return column;
    }

    /** Did the control ticker see no liquid anywhere here last time? If some is added later, it is woken. */
    public boolean isDry() {
        return dryColumns >= COLUMNS;
    }

    /** Now there can also be something here that did not count before. */
    public void lookAgain() {
        dryColumns = 0;
    }

    /**
     * On to the next column.
     *
     * @return {@code true} if that was the last of all of them
     */
    public boolean columnDone(boolean wet) {
        dryColumns = wet ? 0 : dryColumns + 1;
        column = (column + 1) % COLUMNS;
        if (column != 0) {
            return false;
        }
        visit = ++visits;
        return true;
    }
}
