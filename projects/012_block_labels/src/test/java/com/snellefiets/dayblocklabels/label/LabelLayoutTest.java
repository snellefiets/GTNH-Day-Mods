package com.snellefiets.dayblocklabels.label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Rectangles, grid and lid, plus the six sides. */
class LabelLayoutTest {

    private static final double EPSILON = 1e-9;
    private static final int BOTTOM_CENTER = 7;
    private static final double[] FULL = { 0, 0, 0, 1, 1, 1 };
    private static final double[] CHEST = { 0.0625, 0, 0.0625, 0.9375, 0.875, 0.9375 };

    @Test
    void nothingSticksOutOfTheFace() {
        for (double w = 4; w <= 16; w += 0.5) for (double h = 4; h <= 16; h += 0.5)
            for (int position = 0; position < 9; position++) for (int n = 0; n <= 3; n++)
                for (int size = 0; size < 3; size++) for (int rotation = 0; rotation < 4; rotation++) {
                    check(w, h, position, n, size, rotation);
                }
    }

    private static void check(double w, double h, int position, int n, int size, int rotation) {
        LabelLayout a = new LabelLayout(w, h, new Arrangement(position, n, size, rotation));
        String where = w + "x"
            + h
            + " position "
            + position
            + ", "
            + n
            + " items, size "
            + size
            + ", rotation "
            + rotation;
        assertEquals(Math.max(1, n), a.itemRectangles.length, where);
        List<LabelLayout.Rectangle> all = new ArrayList<>(Arrays.asList(a.itemRectangles));
        Collections.addAll(all, a.whole, a.line, a.hitArea);
        for (LabelLayout.Rectangle r : all) {
            assertTrue(r.width > 0 && r.height > 0, where);
            assertTrue(r.x >= -EPSILON && r.y >= -EPSILON, where);
            assertTrue(r.right() <= w + EPSILON && r.top() <= h + EPSILON, where);
        }
        for (int i = 0; i < a.itemRectangles.length; i++) {
            LabelLayout.Rectangle r = a.itemRectangles[i];
            assertEquals(r.width, r.height, EPSILON, where);
            assertFalse(intersects(r, a.hitArea), where + ": the item cannot be clicked");
            for (int j = 0; j < i; j++) assertFalse(intersects(r, a.itemRectangles[j]), where + ": items overlap");
        }
        assertTrue(a.hitArea.x <= a.line.x + EPSILON && a.hitArea.y <= a.line.y + EPSILON, where);
        assertTrue(a.hitArea.right() >= a.line.right() - EPSILON && a.hitArea.top() >= a.line.top() - EPSILON, where);
        assertEquals(1, Math.min(a.line.width, a.line.height), EPSILON, where + ": the line stays 1 high");
    }

    /** One item in M, not rotated. */
    private static LabelLayout layout(double width, double height, int position) {
        return new LabelLayout(width, height, new Arrangement(position, 1, LabelLayout.MEDIUM, 0));
    }

    private static boolean intersects(LabelLayout.Rectangle a, LabelLayout.Rectangle b) {
        return a.x < b.right() - EPSILON && b.x < a.right() - EPSILON
            && a.y < b.top() - EPSILON
            && b.y < a.top() - EPSILON;
    }

    @Test
    void smallMediumAndLargeAre3And5And8PixelsIfTheyFit() {
        double[] expected = { 3, 5, 8 };
        for (int size = 0; size < 3; size++)
            assertEquals(expected[size], new LabelLayout(16, 16, new Arrangement(4, 1, size, 0)).itemSize, EPSILON);
        // Three in M get smaller on a chest
        assertEquals(11.0 / 3, new LabelLayout(14, 14, new Arrangement(7, 3, 1, 0)).itemSize, EPSILON);
    }

    /** The line lies below the items, seen from there: bottom, left, top, right. */
    @Test
    void rotatesClockwise() {
        for (int rotation = 0; rotation < 4; rotation++) {
            LabelLayout a = new LabelLayout(16, 16, new Arrangement(4, 2, 1, rotation));
            LabelLayout.Rectangle first = a.itemRectangles[0];
            LabelLayout.Rectangle second = a.itemRectangles[1];
            String where = "Rotation " + rotation;
            assertEquals(rotation == 0, a.line.top() <= first.y, where);
            assertEquals(rotation == 1, a.line.right() <= first.x, where);
            assertEquals(rotation == 2, a.line.y >= first.top(), where);
            assertEquals(rotation == 3, a.line.x >= first.right(), where);
            // The second item: right, below, left, above
            assertEquals(rotation == 0, second.x >= first.right(), where);
            assertEquals(rotation == 1, second.top() <= first.y, where);
            assertEquals(rotation == 2, second.right() <= first.x, where);
            assertEquals(rotation == 3, second.y >= first.top(), where);
        }
    }

    /** This is where they were in version 0.1.0. */
    @Test
    void oldLabelsStayWhereTheyWere() {
        for (double b : new double[] { 4, 14, 16 }) for (int position = 0; position < 9; position++) {
            LabelLayout a = new LabelLayout(b, b, new Arrangement(position, 0, LabelLayout.MEDIUM, 0));
            double itemSize = Math.min(5, b - 2.5);
            double x = 0.5 + (b - 2 - Math.min(5, b - 2.5)) * (position % 3) / 2;
            double y = 0.5 + (b - 2.5 - itemSize) * (2 - position / 3) / 2;
            assertEquals(itemSize, a.itemSize, EPSILON);
            assertEquals(x, a.line.x, EPSILON);
            assertEquals(y, a.line.y, EPSILON);
            assertEquals(itemSize + 1, a.line.width, EPSILON);
            assertEquals(x + 0.5, a.itemRectangles[0].x, EPSILON);
            assertEquals(y + 1.5, a.itemRectangles[0].y, EPSILON);
        }
    }

    @Test
    void clickAndPositionMatch() {
        for (double b : new double[] { 14, 15, 16 }) for (int position = 0; position < 9; position++) {
            LabelLayout a = layout(b, b, position);
            double middleU = a.whole.x + a.whole.width / 2;
            double middleV = a.whole.y + a.whole.height / 2;
            assertEquals(position, LabelLayout.position(b, b, middleU, middleV), "Center of the label, width " + b);
        }
        assertEquals(0, LabelLayout.position(16, 16, 0, 16));
        assertEquals(8, LabelLayout.position(16, 16, 16, 0));
        assertEquals(BOTTOM_CENTER, LabelLayout.position(14, 14, 7, 1));
    }

    @Test
    void bottomCenterFitsBelowTheLatch() {
        LabelLayout a = layout(14, 14, BOTTOM_CENTER);
        assertEquals(5, a.itemRectangles[0].width, EPSILON);
        assertEquals(7, a.itemRectangles[0].top(), EPSILON);
        assertEquals(7, a.itemRectangles[0].x + a.itemRectangles[0].width / 2, EPSILON);
    }

    @Test
    void onAChestOnlyWhatSitsOnTheLidDisappears() {
        for (int position = 0; position < 9; position++)
            assertEquals(position < 6, layout(14, 14, position).reachesAbove(9), "Position " + position);
    }

    @Test
    void nothingFitsOnAFaceSmallerThan4Pixels() {
        assertTrue(LabelLayout.fits(4, 4));
        assertFalse(LabelLayout.fits(3.5, 16));
        assertFalse(LabelLayout.fits(16, 2));
    }

    @Test
    void everySideIsRightHandedAndLiesOutside() {
        for (int side = 0; side < 6; side++) for (int facing = 0; facing < 4; facing++) {
            BlockFace f = new BlockFace(CHEST, side, facing);
            String where = "Side " + side + ", facing " + facing;
            int[] right = f.right;
            int[] up = f.up;
            // Otherwise the picture would be mirrored
            assertEquals(f.out[0], right[1] * up[2] - right[2] * up[1], where);
            assertEquals(f.out[1], right[2] * up[0] - right[0] * up[2], where);
            assertEquals(f.out[2], right[0] * up[1] - right[1] * up[0], where);
            assertEquals(14, f.width, EPSILON, where);
            assertEquals(14, f.height, EPSILON, where);
            double[] box = f.box(new LabelLayout.Rectangle(0, 0, f.width, f.height), 0);
            int axis = side < 2 ? 1 : side < 4 ? 2 : 0;
            double expected = CHEST[axis + (side % 2 == 0 ? 0 : 3)];
            for (int i = 0; i < 3; i++) {
                assertEquals(i == axis ? expected : CHEST[i], box[i], EPSILON, where);
                assertEquals(i == axis ? expected : CHEST[i + 3], box[i + 3], EPSILON, where);
            }
        }
    }

    @Test
    void pointOnAFaceIsFoundAgainAtTheSameSpot() {
        for (int side = 0; side < 6; side++) for (int facing = 0; facing < 4; facing++) {
            BlockFace f = new BlockFace(CHEST, side, facing);
            double[] position = f.point(3, 5, 2);
            assertEquals(3, f.u(position[0], position[1], position[2]), EPSILON);
            assertEquals(5, f.v(position[0], position[1], position[2]), EPSILON);
            assertEquals(2, f.n(position[0], position[1], position[2]), EPSILON);
        }
    }

    @Test
    void onTopThePictureFacesWhoeverStandsInFront() {
        // Facing 2 is north: further away means smaller z, right is east
        BlockFace f = new BlockFace(FULL, 1, 2);
        assertEquals(16, f.v(0.5, 1, 0), EPSILON);
        assertEquals(16, f.u(1, 1, 0.5), EPSILON);
        // In front of the south side you look north, right is east there, too
        BlockFace south = new BlockFace(FULL, 3, 0);
        assertEquals(16, south.u(1, 0, 1), EPSILON);
        assertEquals(0, south.v(1, 0, 1), EPSILON);
    }
}
