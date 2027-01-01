package com.snellefiets.dayblocklabels.client;

/** Rows of which only a few are visible at once. It only calculates, in pixels from the top of the first one. */
final class ScrolledRows {

    static final int NONE = -1;

    private final int visible;
    private final int spacing;
    private final int height;
    /** The row at the top. */
    private int first;

    /** @param height of a row, the rest of the spacing belongs to none */
    ScrolledRows(int visible, int spacing, int height) {
        this.visible = visible;
        this.spacing = spacing;
        this.height = height;
    }

    int first() {
        return first;
    }

    /** @param rows negative scrolls up */
    void scroll(int rows, int count) {
        first += rows;
        keepInRange(count);
    }

    /** Rows may have gone since the last time. */
    void keepInRange(int count) {
        first = Math.max(0, Math.min(count - visible, first));
    }

    boolean isTooLong(int count) {
        return count > visible;
    }

    /** @return which row is there, otherwise {@link #NONE} */
    int at(int down, int count) {
        if (down < 0 || down >= visible * spacing || down % spacing >= height) return NONE;
        int row = first + down / spacing;
        return row < count ? row : NONE;
    }

    int barHeight(int count) {
        return track() * visible / count;
    }

    int barTop(int count) {
        return (track() - barHeight(count)) * first / (count - visible);
    }

    private int track() {
        return visible * spacing - 1;
    }
}
