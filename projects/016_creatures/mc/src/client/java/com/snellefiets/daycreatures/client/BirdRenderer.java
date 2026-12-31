package com.snellefiets.daycreatures.client;

import java.util.Locale;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

import org.joml.Matrix4f;

import com.snellefiets.daycreatures.bird.BirdKind;
import com.snellefiets.daycreatures.bird.BirdPose;
import com.snellefiets.daycreatures.bird.EntityWinged;

/** Draws one kind of bird. */
final class BirdRenderer extends AnimalRenderer<EntityWinged> {

    /** Part of its width. */
    private static final float SHADOW = 0.6F;

    private final BirdShape shape;
    private final ModelBird model;
    private final Identifier texture;
    /** With its eyes closed, if one can see that. */
    private final Identifier asleep;

    BirdRenderer(EntityRendererProvider.Context context, BirdKind kind) {
        super(context, kind.width * SHADOW);
        shape = BirdShape.of(kind);
        model = new ModelBird(shape);
        texture = texture(
            shape.name()
                .toLowerCase(Locale.ROOT));
        asleep = shape == BirdShape.OWL ? texture("owl_asleep") : texture;
    }

    @Override
    Identifier texture(EntityWinged bird) {
        return bird.pose() == BirdPose.SLEEP ? asleep : texture;
    }

    @Override
    float size(EntityWinged bird, float partialTicks) {
        return shape.scale;
    }

    @Override
    void pose(EntityWinged bird, Motion motion, Mesh mesh, Matrix4f place) {
        model.draw(bird, motion, mesh, place);
    }
}
