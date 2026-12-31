package com.snellefiets.daycreatures.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

/**
 * One part of a model: some boxes around a joint, and more parts that hang on it. Everything in pixels, y goes down.
 * Minecraft changes its own models every now and then, so ours only need a place to put their corners.
 */
final class Bone {

    private static final float PIXEL = 1 / 16F;

    private final int textureWidth;
    private final int textureHeight;
    private int u;
    private int v;
    final List<Box> boxes = new ArrayList<>();
    final List<Bone> children = new ArrayList<>();

    float rotationPointX;
    float rotationPointY;
    float rotationPointZ;
    /** In radians, turned around x first, then y, then z. */
    float rotateAngleX;
    float rotateAngleY;
    float rotateAngleZ;
    boolean showModel = true;

    /** Two opposite corners. */
    record Box(float[] from, float[] to, float[][] picture) {

        /** One of the eight corners. Bit 0 is x, bit 1 is y and bit 2 is z. */
        float[] corner(int number) {
            float[] corner = new float[3];
            for (int i = 0; i < 3; i++) corner[i] = (number >> i & 1) == 0 ? from[i] : to[i];
            return corner;
        }
    }

    Bone(int textureWidth, int textureHeight) {
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    void setRotationPoint(float x, float y, float z) {
        rotationPointX = x;
        rotationPointY = y;
        rotationPointZ = z;
    }

    void addChild(Bone child) {
        children.add(child);
    }

    /** Where the pictures of the next boxes start. */
    Bone setTextureOffset(int left, int top) {
        u = left;
        v = top;
        return this;
    }

    void addBox(float x, float y, float z, int width, int height, int depth) {
        addBox(new float[] { x, y, z }, new int[] { width, height, depth }, 0);
    }

    /** @param outwards every side is moved that far, the picture stays as it is */
    void addBox(float[] corner, int[] size, float outwards) {
        float[] from = new float[3];
        float[] to = new float[3];
        for (int i = 0; i < 3; i++) {
            from[i] = corner[i] - outwards;
            to[i] = corner[i] + size[i] + outwards;
        }
        boxes.add(new Box(from, to, picture(size)));
    }

    /** The six sides of a box unfolded, each as left, top, right and bottom, in the order of {@link Mesh#SIDES}. */
    private float[][] picture(int[] size) {
        int width = size[0];
        int height = size[1];
        int depth = size[2];
        int front = u + depth;
        int right = front + width;
        int below = v + depth;
        int bottom = below + height;
        return new float[][] { part(right, below, right + depth, bottom), part(u, below, front, bottom),
            part(front, v, right, below), part(right, below, right + width, v), part(front, below, right, bottom),
            part(right + depth, below, right + depth + width, bottom) };
    }

    private float[] part(float left, float top, float right, float bottom) {
        return new float[] { left / textureWidth, top / textureHeight, right / textureWidth, bottom / textureHeight };
    }

    /** Adds everything that is visible of it. */
    void addTo(Mesh mesh, Matrix4f parent) {
        if (!showModel) return;
        Matrix4f place = new Matrix4f(parent)
            .translate(rotationPointX * PIXEL, rotationPointY * PIXEL, rotationPointZ * PIXEL)
            .rotateZ(rotateAngleZ)
            .rotateY(rotateAngleY)
            .rotateX(rotateAngleX);
        for (Box box : boxes) mesh.add(box, new Matrix4f(place).scale(PIXEL));
        for (Bone child : children) child.addTo(mesh, place);
    }
}
