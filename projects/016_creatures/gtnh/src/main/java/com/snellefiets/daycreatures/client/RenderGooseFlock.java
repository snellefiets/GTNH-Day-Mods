package com.snellefiets.daycreatures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.snellefiets.daycreatures.goose.FlockRoute;
import com.snellefiets.daycreatures.goose.GooseFlock;

/** Draws all geese of a flock. They fade away towards the end of the view distance instead of vanishing. */
public final class RenderGooseFlock extends Render {

    private static final float PIXEL = 0.0625F;
    /** The middle of a goose is this far above the ground of its model, in blocks. */
    private static final float MIDDLE = 1.12F;
    private static final int FADE_TICKS = 60;
    /** Parts of the view distance. */
    private static final double CLEAR = 0.65;
    private static final double GONE = 0.92;
    /** So far they are apart in their wing beats, in seconds. */
    private static final float UNEVEN = 3;

    private final ModelBird model = new ModelBird(BirdShape.WILD_GOOSE);
    private final BirdPoses pose = new BirdPoses(BirdShape.WILD_GOOSE);
    private final ResourceLocation texture = RenderBird.texture("wild_goose");

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return texture;
    }

    /** @param x and y and z of the first one, seen from the camera */
    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        GooseFlock flock = (GooseFlock) entity;
        FlockRoute route = flock.route();
        float ticks = flock.ticksExisted + partialTicks;
        float presence = flock.presence(partialTicks, FADE_TICKS);
        bindEntityTexture(entity);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        for (int i = 0; i < route.count; i++) {
            double[] place = route.place(i, ticks);
            double[] at = { x + place[0], y + place[1], z + place[2] };
            float alpha = presence * nearness(Math.sqrt(at[0] * at[0] + at[1] * at[1] + at[2] * at[2]));
            if (alpha <= 0) continue;
            GL11.glColor4f(1, 1, 1, alpha);
            goose(route, at, ticks / 20 + BirdPoses.noise(i, route.seed % 100) * UNEVEN);
        }
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static float nearness(double distance) {
        double view = Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16;
        return (float) Math.max(0, Math.min(1, (GONE * view - distance) / ((GONE - CLEAR) * view)));
    }

    private void goose(FlockRoute route, double[] at, float time) {
        GL11.glPushMatrix();
        GL11.glTranslated(at[0], at[1], at[2]);
        // The model looks to -z once it is turned upright
        GL11.glRotated(-90 - Math.toDegrees(route.direction), 0, 1, 0);
        GL11.glScalef(-BirdShape.WILD_GOOSE.scale, -BirdShape.WILD_GOOSE.scale, BirdShape.WILD_GOOSE.scale);
        GL11.glTranslatef(0, -MIDDLE, 0);
        pose.beat(time, 0);
        model.draw(pose, PIXEL);
        GL11.glPopMatrix();
    }
}
