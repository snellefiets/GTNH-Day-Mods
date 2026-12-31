package com.snellefiets.daycreatures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;

import com.snellefiets.daycreatures.goose.EntityWildGeese;
import com.snellefiets.daycreatures.goose.FlockRoute;

/** Draws all geese of a flock. They fade away towards the end of the view distance instead of vanishing. */
final class GeeseRenderer extends PictureRenderer<EntityWildGeese> {

    /** The middle of a goose is this far above the ground of its model, in blocks. */
    private static final float MIDDLE = 1.12F;
    private static final int FADE_TICKS = 60;
    /** Parts of the view distance. */
    private static final double CLEAR = 0.65;
    private static final double GONE = 0.92;
    /** So far they are apart in their wing beats, in seconds. */
    private static final float UNEVEN = 3;
    private static final int WHITE = 0xFFFFFF;
    private static final int OPAQUE = 255;
    private static final int DAYLIGHT = 15;

    private final ModelBird model = new ModelBird(BirdShape.WILD_GOOSE);
    private final BirdPoses pose = new BirdPoses(BirdShape.WILD_GOOSE);

    GeeseRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    /** They are not where Minecraft thinks they are. */
    @Override
    protected boolean affectedByCulling(EntityWildGeese flock) {
        return false;
    }

    @Override
    protected int getSkyLightLevel(EntityWildGeese flock, BlockPos at) {
        return DAYLIGHT;
    }

    @Override
    void paint(EntityWildGeese flock, Picture picture, float partialTicks) {
        FlockRoute route = flock.route();
        if (route == null) return;
        picture.texture = texture("wild_goose");
        picture.isTranslucent = true;
        picture.mesh = new Mesh();
        Vec3 camera = Minecraft.getInstance()
            .getEntityRenderDispatcher().camera.position();
        float ticks = flock.age(partialTicks);
        float presence = flock.presence(partialTicks, FADE_TICKS);
        double[] leader = flock.leader(partialTicks);
        for (int i = 0; i < route.count; i++) {
            double[] place = route.place(i, ticks);
            Vec3 at = new Vec3(leader[0] + place[0], leader[1] + place[1], leader[2] + place[2]);
            int alpha = Math.round(OPAQUE * presence * nearness(at.distanceTo(camera)));
            if (alpha <= 0) continue;
            picture.mesh.dye(alpha << 24 | WHITE);
            Vec3 offset = at.subtract(picture.x, picture.y, picture.z);
            pose.beat(ticks / 20 + BirdPoses.noise(i, route.seed % 100) * UNEVEN, 0);
            model.draw(pose, picture.mesh, place(offset, route.direction));
        }
    }

    private static float nearness(double distance) {
        double view = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
        return (float) Math.max(0, Math.min(1, (GONE * view - distance) / ((GONE - CLEAR) * view)));
    }

    /** The model looks to -z once it is turned upright. */
    private static Matrix4f place(Vec3 at, double direction) {
        float scale = BirdShape.WILD_GOOSE.scale;
        return new Matrix4f().translate((float) at.x, (float) at.y, (float) at.z)
            .rotateY((float) (-Math.PI / 2 - direction))
            .scale(-scale, -scale, scale)
            .translate(0, -MIDDLE, 0);
    }
}
