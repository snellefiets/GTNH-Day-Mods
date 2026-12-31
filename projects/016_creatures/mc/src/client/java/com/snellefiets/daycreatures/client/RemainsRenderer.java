package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;

import org.joml.Matrix4f;

import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.place.EntityRemains;

/** Draws a tuft of fur and next to it a few small bones. The less is left, the smaller is the fur. */
final class RemainsRenderer extends PictureRenderer<EntityRemains> {

    private static final int TEXTURE_WIDTH = 32;
    private static final int TEXTURE_HEIGHT = 16;
    private static final float SCALE = 0.7F;
    /** So small the fur gets before it is gone. */
    private static final float SMALLEST = 0.4F;
    private static final int FOX = 0xFFC4682E;
    private static final int DEER = 0xFFB27240;
    private static final int HARE = 0xFF9A7448;
    private static final int HEDGEHOG = 0xFF6E543C;
    private static final int OTTER = 0xFF6B4A30;
    private static final int SQUIRREL = 0xFFA0562A;

    private final Bone fur = new Bone(TEXTURE_WIDTH, TEXTURE_HEIGHT);
    private final Bone bones = new Bone(TEXTURE_WIDTH, TEXTURE_HEIGHT);

    /** The numbers have to match art/draw_remains.py of Day Creatures. */
    RemainsRenderer(EntityRendererProvider.Context context) {
        super(context);
        fur.setTextureOffset(0, 0)
            .addBox(-3, -1, -2.5F, 6, 1, 5);
        fur.setTextureOffset(0, 6)
            .addBox(-1.5F, -2, -1, 3, 1, 3);
        // Side by side, one of them longer than the other
        bones.setTextureOffset(12, 6)
            .addBox(3.6F, -1, -2, 1, 1, 4);
        bones.setTextureOffset(22, 6)
            .addBox(5.2F, -1, -1, 1, 1, 3);
    }

    @Override
    void paint(EntityRemains remains, Picture picture, float partialTicks) {
        Matrix4f place = new Matrix4f().rotateY((float) Math.toRadians(180 - remains.getYRot()))
            .scale(-SCALE, -SCALE, SCALE);
        picture.texture = texture("remains");
        picture.mesh = new Mesh();
        bones.addTo(picture.mesh, place);
        picture.mesh.dye(colour(remains.species()));
        fur.addTo(picture.mesh, place.scale(SMALLEST + (1 - SMALLEST) * remains.left()));
    }

    private static int colour(Species species) {
        return switch (species) {
            case DEER -> DEER;
            case FOX -> FOX;
            case HARE -> HARE;
            case HEDGEHOG -> HEDGEHOG;
            case OTTER -> OTTER;
            default -> SQUIRREL;
        };
    }
}
