package com.snellefiets.daylib.glass.client;

/** How far a page is moved up that is higher than its window. All in pixels. */
final class Scroll {

    private int page;
    private int window;
    private int offset;

    /** Both can change at any time. */
    void fit(int pageHeight, int windowHeight) {
        page = pageHeight;
        window = windowHeight;
        move(0);
    }

    void move(int pixels) {
        offset = Math.max(0, Math.min(page - window, offset + pixels));
    }

    int offset() {
        return offset;
    }

    boolean isNeeded() {
        return page > window;
    }

    int barStart() {
        return offset * window / page;
    }

    int barEnd() {
        return (offset + window) * window / page;
    }
}
