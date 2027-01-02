package com.snellefiets.dayblocklabels.label;

/**
 * Where item and line lie on a face, in pixels from the bottom left. Picture, aiming and lid all calculate with
 * this, so you hit exactly what you see. Works without Minecraft classes.
 */
public final class LabelLayout {

    /** Nothing can be attached to anything smaller. */
    public static final double SMALLEST_FACE = 4;

    /** This many items fit on a label. */
    public static final int MAX_ITEMS = 3;
    /** The middle one of three sizes. */
    public static final int MEDIUM = 1;

    /** Edge length of an item with S, M and L. */
    private static final double[] ITEM_SIZES = { 3, 5, 8 };
    /** The line is always this high. */
    public static final double LINE = 1;
    private static final double GAP = 0.5;

    /** Left, bottom, width, height. */
    public static final class Rectangle {

        public final double x;
        public final double y;
        public final double width;
        public final double height;

        Rectangle(double x, double y, double width, double height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public double right() {
            return x + width;
        }

        public double top() {
            return y + height;
        }
    }

    /** Everything together, on the face. */
    public final Rectangle whole;
    /** A little higher than the line, so that it is easy to hit. On the face. */
    public final Rectangle hitArea;
    public final Rectangle line;
    /** Always square, read from left to right. At least one, even if the label is still empty. */
    public final Rectangle[] itemRectangles;

    /** Quarter turns clockwise. */
    public final int rotation;
    /** Edge length of an item. */
    public final double itemSize;
    /** The line is this long, so unrotated this is the width of the label. */
    public final double length;
    /** From the line to the top edge of the items. */
    public final double thickness;

    /** @param width of the face */
    public LabelLayout(double width, double height, Arrangement label) {
        rotation = label.rotation;
        int n = Math.max(1, Math.min(MAX_ITEMS, label.items));
        boolean sideways = rotation % 2 != 0;
        // Room along the line and across it, with a gap all around
        double along = (sideways ? height : width) - 2 * GAP;
        double across = (sideways ? width : height) - 2 * GAP;
        itemSize = Math.min(ITEM_SIZES[label.size], Math.min((along - (n + 1) * GAP) / n, across - GAP - LINE));
        length = n * itemSize + (n + 1) * GAP;
        thickness = itemSize + GAP + LINE;

        double w = sideways ? thickness : length;
        double h = sideways ? length : thickness;
        double x = GAP + (width - 2 * GAP - w) * (label.position % 3) / 2;
        double y = GAP + (height - 2 * GAP - h) * (2 - label.position / 3) / 2;
        whole = new Rectangle(x, y, w, h);
        line = rotated(0, 0, length, LINE);
        hitArea = rotated(0, -GAP, length, LINE + 2 * GAP);
        itemRectangles = new Rectangle[n];
        for (int i = 0; i < n; i++) itemRectangles[i] = rotated(itemX(i), LINE + GAP, itemSize, itemSize);
    }

    /** @return left edge of this item as long as nothing is rotated */
    public double itemX(int index) {
        return GAP + index * (itemSize + GAP);
    }

    /** Converts from the unrotated label to the face. */
    private Rectangle rotated(double x, double y, double w, double h) {
        switch (rotation) {
            case 1:
                return new Rectangle(whole.x + y, whole.y + length - x - w, h, w);
            case 2:
                return new Rectangle(whole.x + length - x - w, whole.y + thickness - y - h, w, h);
            case 3:
                return new Rectangle(whole.x + thickness - y - h, whole.y + x, h, w);
            default:
                return new Rectangle(whole.x + x, whole.y + y, w, h);
        }
    }

    public static boolean fits(double width, double height) {
        return width >= SMALLEST_FACE - 0.001 && height >= SMALLEST_FACE - 0.001;
    }

    /** @return the position you click at this spot */
    public static int position(double width, double height, double u, double v) {
        return 3 * (2 - third(v / height)) + third(u / width);
    }

    private static int third(double fraction) {
        return Math.max(0, Math.min(2, (int) Math.floor(fraction * 3)));
    }

    /** Does any of it reach above this height? On a chest this is the height of the bottom edge of the lid. */
    public boolean reachesAbove(double v) {
        return whole.top() > v + 0.001;
    }
}
