package com.snellefiets.daycreatures.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

/** Finds how far down a posed model reaches, in model pixels, where y goes down. */
final class LowestPoint {

    private static final int CORNERS = 8;

    private LowestPoint() {}

    /** @param leftOut a part that may hang through the floor without carrying the animal, like its tail */
    static float of(ModelRenderer part, ModelRenderer leftOut) {
        float lowest = -Float.MAX_VALUE;
        for (float[] corner : corners(part, leftOut)) lowest = Math.max(lowest, corner[1]);
        return lowest;
    }

    /** All corners of what is visible of a part and its children, seen from the parent of the part. */
    private static List<float[]> corners(ModelRenderer part, ModelRenderer leftOut) {
        List<float[]> corners = new ArrayList<>();
        if (!part.showModel) return corners;
        for (Object box : part.cubeList) addCorners(corners, (ModelBox) box);
        if (part.childModels != null) {
            for (Object child : part.childModels) {
                if (child != leftOut) corners.addAll(corners((ModelRenderer) child, leftOut));
            }
        }
        for (float[] corner : corners) place(part, corner);
        return corners;
    }

    private static void addCorners(List<float[]> corners, ModelBox box) {
        for (int i = 0; i < CORNERS; i++) {
            float x = (i & 1) == 0 ? box.posX1 : box.posX2;
            float y = (i & 2) == 0 ? box.posY1 : box.posY2;
            float z = (i & 4) == 0 ? box.posZ1 : box.posZ2;
            corners.add(new float[] { x, y, z });
        }
    }

    /** The same order as ModelRenderer draws with: turned around x first, then y, then z, then moved to the joint. */
    private static void place(ModelRenderer part, float[] point) {
        turn(point, 1, 2, part.rotateAngleX);
        turn(point, 2, 0, part.rotateAngleY);
        turn(point, 0, 1, part.rotateAngleZ);
        point[0] += part.rotationPointX;
        point[1] += part.rotationPointY;
        point[2] += part.rotationPointZ;
    }

    private static void turn(float[] point, int first, int second, float angle) {
        float cos = MathHelper.cos(angle);
        float sin = MathHelper.sin(angle);
        float a = point[first];
        float b = point[second];
        point[first] = a * cos - b * sin;
        point[second] = a * sin + b * cos;
    }
}
