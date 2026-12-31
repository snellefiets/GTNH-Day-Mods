package com.snellefiets.daycreatures.client;

import java.util.Arrays;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** The corners of a model at one moment. Minecraft draws them later, when the model already holds another pose. */
final class Mesh {

    /** Corners of the sides of a box, see {@link Bone.Box#corner}: +x, -x, -y, +y, -z and +z. */
    static final int[][] SIDES = { { 5, 1, 3, 7 }, { 0, 4, 6, 2 }, { 5, 4, 0, 1 }, { 3, 2, 6, 7 }, { 1, 0, 2, 3 },
        { 4, 5, 7, 6 } };
    private static final int[][] OUTWARDS = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, -1, 0 }, { 0, 1, 0 }, { 0, 0, -1 },
        { 0, 0, 1 } };
    private static final int WHITE = 0xFFFFFFFF;

    /** x, y, z, u, v and the three numbers of where the side looks. */
    private static final int NUMBERS = 8;

    private float[] numbers = new float[NUMBERS * 4 * SIDES.length * 16];
    private int[] colours = new int[4 * SIDES.length * 16];
    private int count;
    private int colour = WHITE;

    /** Everything from here on gets this colour, alpha first. */
    void dye(int colour) {
        this.colour = colour;
    }

    void add(Bone.Box box, Matrix4f place) {
        Vector3f[] corners = new Vector3f[8];
        for (int i = 0; i < corners.length; i++) corners[i] = place.transformPosition(new Vector3f(box.corner(i)));
        for (int side = 0; side < SIDES.length; side++) {
            int[] out = OUTWARDS[side];
            Vector3f outwards = place.transformDirection(new Vector3f(out[0], out[1], out[2]))
                .normalize();
            float[] picture = box.picture()[side];
            for (int i = 0; i < 4; i++) {
                float u = i == 0 || i == 3 ? picture[2] : picture[0];
                float v = i < 2 ? picture[1] : picture[3];
                add(corners[SIDES[side][i]], new float[] { u, v }, outwards);
            }
        }
    }

    private void add(Vector3f corner, float[] picture, Vector3f outwards) {
        if (count == colours.length) {
            numbers = Arrays.copyOf(numbers, numbers.length * 2);
            colours = Arrays.copyOf(colours, colours.length * 2);
        }
        float[] all = { corner.x, corner.y, corner.z, picture[0], picture[1], outwards.x, outwards.y, outwards.z };
        System.arraycopy(all, 0, numbers, count * NUMBERS, NUMBERS);
        colours[count] = colour;
        count++;
    }

    void draw(PoseStack.Pose place, VertexConsumer out, int light, int overlay) {
        for (int i = 0; i < count; i++) {
            int at = i * NUMBERS;
            out.addVertex(place, numbers[at], numbers[at + 1], numbers[at + 2])
                .setColor(colours[i])
                .setUv(numbers[at + 3], numbers[at + 4])
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(place, numbers[at + 5], numbers[at + 6], numbers[at + 7]);
        }
    }
}
