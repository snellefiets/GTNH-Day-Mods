package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import org.joml.Matrix4f;

import com.snellefiets.daycreatures.squirrel.EntitySquirrel;
import com.snellefiets.daycreatures.squirrel.Pose;

/** Draws the squirrel, on the ground, flat on the bark and in mid-air. */
final class SquirrelRenderer extends AnimalRenderer<EntitySquirrel> {

    static final float SCALE = 0.5F;
    private static final float SHADOW = 0.2F;

    private final ModelSquirrel model = new ModelSquirrel();

    SquirrelRenderer(EntityRendererProvider.Context context) {
        super(context, SHADOW);
    }

    @Override
    Identifier texture(EntitySquirrel squirrel) {
        return texture("squirrel_" + squirrel.getFur().name);
    }

    @Override
    float size(EntitySquirrel squirrel, float partialTicks) {
        return SCALE * squirrel.appearance()
            .scale(partialTicks);
    }

    @Override
    void pose(EntitySquirrel squirrel, Motion motion, Mesh mesh, Matrix4f place) {
        model.draw(squirrel, motion, mesh, place);
    }

    @Override
    void turn(EntitySquirrel squirrel, Motion motion, Matrix4f place) {
        Pose now = squirrel.appearance()
            .pose();
        Pose before = squirrel.appearance()
            .poseBefore();
        float blend = squirrel.appearance()
            .blend(motion.partialTicks);
        float climbing = mix(before.climbing(), now.climbing(), blend);
        float middle = squirrel.getBbHeight() / 2;
        if (climbing > 0 && squirrel.deathTime == 0) {
            float wall = Mth.wrapDegrees(
                squirrel.appearance()
                    .trunkYaw() - motion.bodyYaw);
            climb(place, new float[] { (float) squirrel.barkDistance(), middle }, climbing, motion.bodyYaw, wall);
            place.rotateY((float) Math.PI * mix(before == Pose.CLIMB_DOWN, now == Pose.CLIMB_DOWN, blend));
            return;
        }
        super.turn(squirrel, motion, place);
        if (now != Pose.LEAP) return;
        place.translate(0, middle, 0)
            .rotateX((float) Math.toRadians(-motion.pitch * blend))
            .translate(0, -middle, 0);
    }

    private static float mix(boolean before, boolean now, float blend) {
        return (before ? 1 - blend : 0) + (now ? blend : 0);
    }
}
