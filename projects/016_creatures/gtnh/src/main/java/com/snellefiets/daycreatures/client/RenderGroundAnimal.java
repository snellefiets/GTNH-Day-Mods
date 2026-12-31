package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.ground.EntityGroundAnimal;
import com.snellefiets.daycreatures.ground.GroundAppearance;
import com.snellefiets.daycreatures.ground.GroundPose;

/** Draws one kind of animal of the ground, also upright against a wall. */
public final class RenderGroundAnimal extends RenderLiving {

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

    private final float size;
    private final float shadow;
    /** In the order of {@link EntityGroundAnimal#picture}. */
    private final ResourceLocation[] coats;

    private RenderGroundAnimal(GroundModel model, float size, float shadow, ResourceLocation[] coats) {
        super(model, shadow);
        this.size = size;
        this.shadow = shadow;
        this.coats = coats;
    }

    public static RenderGroundAnimal hare() {
        return new RenderGroundAnimal(new ModelHare(), HARE_SIZE, HARE_SHADOW, coats("hare", "brown", "tawny", "gray"));
    }

    public static RenderGroundAnimal mouse() {
        return new RenderGroundAnimal(
            new ModelMouse(),
            MOUSE_SIZE,
            MOUSE_SHADOW,
            coats("mouse", "brown", "gray", "tan"));
    }

    public static RenderGroundAnimal fox() {
        return new RenderGroundAnimal(new ModelFox(), FOX_SIZE, FOX_SHADOW, coats("fox", "red", "sandy", "dark"));
    }

    public static RenderGroundAnimal hedgehog() {
        return new RenderGroundAnimal(
            new ModelHedgehog(),
            HEDGEHOG_SIZE,
            HEDGEHOG_SHADOW,
            coats("hedgehog", "brown", "light"));
    }

    public static RenderGroundAnimal deer() {
        return new RenderGroundAnimal(new ModelDeer(), DEER_SIZE, DEER_SHADOW, coats("deer", "doe", "buck", "fawn"));
    }

    public static RenderGroundAnimal otter() {
        return new RenderGroundAnimal(new ModelOtter(), OTTER_SIZE, OTTER_SHADOW, coats("otter", "brown", "dark"));
    }

    private static ResourceLocation[] coats(String kind, String... names) {
        ResourceLocation[] coats = new ResourceLocation[names.length];
        for (int i = 0; i < names.length; i++) {
            coats[i] = new ResourceLocation(DayCreatures.MOD_ID, "textures/entity/" + kind + "_" + names[i] + ".png");
        }
        return coats;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return coats[((EntityGroundAnimal) entity).picture() % coats.length];
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        float scale = size * ((EntityGroundAnimal) entity).appearance()
            .scale(partialTicks);
        GL11.glScalef(scale, scale, scale);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        shadowSize = shadow * ((EntityGroundAnimal) entity).appearance()
            .scale(partialTicks);
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    /** From here on the nose points to -z, up is +y and the feet are at 0. */
    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
        float climbing = climbing(((EntityGroundAnimal) entity).appearance(), partialTicks);
        if (climbing == 0 || entity.deathTime > 0) {
            super.rotateCorpse(entity, age, yaw, partialTicks);
            return;
        }
        // The body turns slower than the animal when it only moves up, so the wall is where the animal itself looks
        float facing = entity.prevRotationYaw
            + MathHelper.wrapAngleTo180_float(entity.rotationYaw - entity.prevRotationYaw) * partialTicks;
        float turn = MathHelper.wrapAngleTo180_float(facing - yaw);
        GL11.glTranslatef(0, climbing * entity.height / 2, 0);
        GL11.glRotatef(180 - yaw - turn * climbing, 0, 1, 0);
        GL11.glTranslatef(0, 0, -climbing * entity.width / 2);
        GL11.glRotatef(90 * climbing, 1, 0, 0);
    }

    /** From 0, on its feet, to 1, upright. */
    private static float climbing(GroundAppearance appearance, float partialTicks) {
        float blend = appearance.blend(partialTicks);
        float before = appearance.poseBefore() == GroundPose.CLIMB ? 1 - blend : 0;
        return before + (appearance.pose() == GroundPose.CLIMB ? blend : 0);
    }
}
