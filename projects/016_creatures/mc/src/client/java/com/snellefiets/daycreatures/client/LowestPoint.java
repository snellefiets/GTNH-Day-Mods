package com.snellefiets.daycreatures.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;

/** Finds how far down a posed model reaches, in model pixels, where y goes down. */
final class LowestPoint {

    private static final int CORNERS = 8;

    private LowestPoint() {}

    /** @param leftOut a part that may hang through the floor without carrying the animal, like its tail */
    static float of(Bone part, Bone leftOut) {
        float lowest = -Float.MAX_VALUE;
        for (float[] corner : corners(part, leftOut)) lowest = Math.max(lowest, corner[1]);
        return lowest;
    }

    /** All corners of what is visible of a part and its children, seen from the parent of the part. */
    private static List<float[]> corners(Bone part, Bone leftOut) {
        List<float[]> corners = new ArrayList<>();
        if (!part.showModel) return corners;
        for (Bone.Box box : part.boxes) for (int i = 0; i < CORNERS; i++) corners.add(box.corner(i));
        for (Bone child : part.children) if (child != leftOut) corners.addAll(corners(child, leftOut));
        for (float[] corner : corners) place(part, corner);
        return corners;
    }

    /** The same order as a bone draws with: turned around x first, then y, then z, then moved to the joint. */
    private static void place(Bone part, float[] point) {
        turn(point, 1, 2, part.rotateAngleX);
        turn(point, 2, 0, part.rotateAngleY);
        turn(point, 0, 1, part.rotateAngleZ);
        point[0] += part.rotationPointX;
        point[1] += part.rotationPointY;
        point[2] += part.rotationPointZ;
    }

    private static void turn(float[] point, int first, int second, float angle) {
        float cos = Mth.cos(angle);
        float sin = Mth.sin(angle);
        float a = point[first];
        float b = point[second];
        point[first] = a * cos - b * sin;
        point[second] = a * sin + b * cos;
    }
}
