package com.snellefiets.daylift.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/** The 3D model of the platform: plate, four walls of the minecart and two bronze claws. */
final class ModelPlatform extends ModelBase {

    /**
     * Position x, y, z, size x, y, z and the spot on the sheet, all in pixels. x points to the right, y up and z away
     * from the rail.
     */
    private static final int[][] BOXES = { { 0, 0, 0, 16, 2, 16, 0, 0 }, // Plate
        { 1, 2, 1, 14, 8, 2, 0, 18 }, // Back wall
        { 1, 2, 13, 14, 8, 2, 0, 28 }, // Front wall
        { 1, 2, 3, 2, 8, 10, 32, 18 }, // Left wall
        { 13, 2, 3, 2, 8, 10, 32, 36 }, // Right wall
        { 2, 2, 0, 3, 10, 1, 0, 38 }, // Left claw
        { 11, 2, 0, 3, 10, 1, 8, 38 } // Right claw
    };

    private static final int CLAWS = 2;

    private final ModelRenderer[] parts = new ModelRenderer[BOXES.length];

    ModelPlatform() {
        textureWidth = 64;
        textureHeight = 64;
        for (int i = 0; i < parts.length; i++) {
            int[] k = BOXES[i];
            parts[i] = new ModelRenderer(this, k[6], k[7]);
            // In Minecraft models y counts downwards. The origin is in the center of the bottom side
            parts[i].addBox(k[0] - 8, -k[1] - k[4], k[2] - 8, k[3], k[4], k[5]);
        }
    }

    /** @param withClaws they are missing on the floor, there the rail lies under the plate */
    void draw(boolean withClaws) {
        int count = withClaws ? parts.length : parts.length - CLAWS;
        for (int i = 0; i < count; i++) parts[i].render(1.0F / 16.0F);
    }
}
