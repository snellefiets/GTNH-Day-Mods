package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import org.joml.Matrix4f;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;

/** Draws an animal on its feet. */
abstract class AnimalRenderer<T extends EntitySmallAnimal> extends PictureRenderer<T> {

    /** From the feet up to where a model begins, in blocks. */
    private static final float MODEL_TOP = 1.5078125F;
    private static final float DYING_TICKS = 20;
    private static final float FALLS_OVER = 1.6F;
    private static final float DEGREE = (float) Math.PI / 180;

    private final float shadow;

    AnimalRenderer(EntityRendererProvider.Context context, float shadow) {
        super(context);
        this.shadow = shadow;
    }

    abstract Identifier texture(T animal);

    /** Of the model. */
    abstract float size(T animal, float partialTicks);

    /** Poses the model and hands over its corners. */
    abstract void pose(T animal, Motion motion, Mesh mesh, Matrix4f place);

    @Override
    final void paint(T animal, Picture picture, float partialTicks) {
        Motion motion = new Motion(animal, partialTicks);
        float size = size(animal, partialTicks);
        Matrix4f place = new Matrix4f();
        turn(animal, motion, place);
        place.scale(-size, -size, size)
            .translate(0, -MODEL_TOP, 0);
        picture.texture = texture(animal);
        picture.shadow = shadow * animal.scale();
        picture.overlay = OverlayTexture
            .pack(OverlayTexture.u(0), OverlayTexture.v(animal.hurtTime > 0 || animal.deathTime > 0));
        picture.mesh = new Mesh();
        pose(animal, motion, picture.mesh, place);
    }

    /** From here on the nose points to -z, up is +y and the feet are at 0. */
    void turn(T animal, Motion motion, Matrix4f place) {
        place.rotateY((180 - motion.bodyYaw) * DEGREE);
        if (animal.deathTime == 0) return;
        float fallen = (animal.deathTime + motion.partialTicks - 1) / DYING_TICKS * FALLS_OVER;
        place.rotateZ((float) (Math.min(1, Math.sqrt(Math.max(0, fallen))) * Math.PI / 2));
    }

    /**
     * Upright against a wall.
     *
     * @param climbing from 0, on its feet, to 1
     * @param wall     in degrees, seen from the body
     */
    static void climb(Matrix4f place, float[] middle, float climbing, float yaw, float wall) {
        place.translate(0, climbing * middle[1], 0)
            .rotateY((180 - yaw - wall * climbing) * DEGREE)
            .translate(0, 0, -climbing * middle[0])
            .rotateX((float) Math.PI / 2 * climbing);
    }
}
