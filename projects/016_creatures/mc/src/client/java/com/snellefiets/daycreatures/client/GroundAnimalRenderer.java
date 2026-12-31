package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import org.joml.Matrix4f;

import com.snellefiets.daycreatures.ground.EntityGroundAnimal;
import com.snellefiets.daycreatures.ground.GroundAppearance;
import com.snellefiets.daycreatures.ground.GroundPose;

/** Draws one kind of animal of the ground, also upright against a wall. */
final class GroundAnimalRenderer extends AnimalRenderer<EntityGroundAnimal> {

    private static final float HARE_SIZE = 0.68F;
    private static final float HARE_SHADOW = 0.3F;
    private static final float MOUSE_SIZE = 0.35F;
    private static final float MOUSE_SHADOW = 0.12F;
    private static final float FOX_SIZE = 0.72F;
    private static final float FOX_SHADOW = 0.4F;
    private static final float HEDGEHOG_SIZE = 0.62F;
    private static final float HEDGEHOG_SHADOW = 0.18F;
    private static final float OTTER_SIZE = 0.72F;
    private static final float OTTER_SHADOW = 0.3F;
    private static final float DEER_SIZE = 0.85F;
    private static final float DEER_SHADOW = 0.5F;

    /** What makes one kind look different from the others. */
    private record Looks(GroundModel model, float size, float shadow, Identifier[] coats) {}

    private final Looks looks;

    private GroundAnimalRenderer(EntityRendererProvider.Context context, Looks looks) {
        super(context, looks.shadow);
        this.looks = looks;
    }

    static GroundAnimalRenderer hare(EntityRendererProvider.Context context) {
        Identifier[] coats = coats("hare", "brown", "tawny", "gray");
        return new GroundAnimalRenderer(context, new Looks(new ModelHare(), HARE_SIZE, HARE_SHADOW, coats));
    }

    static GroundAnimalRenderer mouse(EntityRendererProvider.Context context) {
        Identifier[] coats = coats("mouse", "brown", "gray", "tan");
        return new GroundAnimalRenderer(context, new Looks(new ModelMouse(), MOUSE_SIZE, MOUSE_SHADOW, coats));
    }

    static GroundAnimalRenderer fox(EntityRendererProvider.Context context) {
        Identifier[] coats = coats("fox", "red", "sandy", "dark");
        return new GroundAnimalRenderer(context, new Looks(new ModelFox(), FOX_SIZE, FOX_SHADOW, coats));
    }

    static GroundAnimalRenderer hedgehog(EntityRendererProvider.Context context) {
        Identifier[] coats = coats("hedgehog", "brown", "light");
        return new GroundAnimalRenderer(context, new Looks(new ModelHedgehog(), HEDGEHOG_SIZE, HEDGEHOG_SHADOW, coats));
    }

    static GroundAnimalRenderer deer(EntityRendererProvider.Context context) {
        Identifier[] coats = coats("deer", "doe", "buck", "fawn");
        return new GroundAnimalRenderer(context, new Looks(new ModelDeer(), DEER_SIZE, DEER_SHADOW, coats));
    }

    static GroundAnimalRenderer otter(EntityRendererProvider.Context context) {
        Identifier[] coats = coats("otter", "brown", "dark");
        return new GroundAnimalRenderer(context, new Looks(new ModelOtter(), OTTER_SIZE, OTTER_SHADOW, coats));
    }

    /** In the order of {@link EntityGroundAnimal#picture}. */
    private static Identifier[] coats(String kind, String... names) {
        Identifier[] coats = new Identifier[names.length];
        for (int i = 0; i < names.length; i++) coats[i] = texture(kind + "_" + names[i]);
        return coats;
    }

    @Override
    Identifier texture(EntityGroundAnimal animal) {
        return looks.coats[animal.picture() % looks.coats.length];
    }

    @Override
    float size(EntityGroundAnimal animal, float partialTicks) {
        return looks.size * animal.appearance()
            .scale(partialTicks);
    }

    @Override
    void pose(EntityGroundAnimal animal, Motion motion, Mesh mesh, Matrix4f place) {
        looks.model.draw(animal, motion, mesh, place);
    }

    @Override
    void turn(EntityGroundAnimal animal, Motion motion, Matrix4f place) {
        float climbing = climbing(animal.appearance(), motion.partialTicks);
        if (climbing == 0 || animal.deathTime > 0) {
            super.turn(animal, motion, place);
            return;
        }
        // The body turns slower than the animal when it only moves up, so the wall is where the animal itself looks
        float wall = Mth.wrapDegrees(animal.getYRot(motion.partialTicks) - motion.bodyYaw);
        float[] middle = { animal.getBbWidth() / 2, animal.getBbHeight() / 2 };
        climb(place, middle, climbing, motion.bodyYaw, wall);
    }

    /** From 0, on its feet, to 1, upright. */
    private static float climbing(GroundAppearance appearance, float partialTicks) {
        float blend = appearance.blend(partialTicks);
        float before = appearance.poseBefore() == GroundPose.CLIMB ? 1 - blend : 0;
        return before + (appearance.pose() == GroundPose.CLIMB ? blend : 0);
    }
}
