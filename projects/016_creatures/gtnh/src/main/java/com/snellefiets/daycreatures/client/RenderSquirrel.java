package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.squirrel.EntitySquirrel;
import com.snellefiets.daycreatures.squirrel.Fur;
import com.snellefiets.daycreatures.squirrel.Pose;

/** Draws the squirrel, on the ground, flat on the bark and in mid-air. */
public final class RenderSquirrel extends RenderLiving {

    static final float SCALE = 0.5F;
    private static final float SHADOW = 0.2F;

    private static final ResourceLocation[] TEXTURES = new ResourceLocation[Fur.values().length];

    static {
        for (Fur fur : Fur.values()) {
            TEXTURES[fur.ordinal()] = new ResourceLocation(
                DayCreatures.MOD_ID,
                "textures/entity/squirrel_" + fur.name + ".png");
        }
    }

    public RenderSquirrel() {
        super(new ModelSquirrel(), SHADOW);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURES[((EntitySquirrel) entity).getFur()
            .ordinal()];
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        float scale = SCALE * ((EntitySquirrel) entity).appearance()
            .scale(partialTicks);
        GL11.glScalef(scale, scale, scale);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        shadowSize = SHADOW * ((EntitySquirrel) entity).appearance()
            .scale(partialTicks);
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    /** From here on the nose points to -z, up is +y and the feet are at 0. */
    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
        EntitySquirrel squirrel = (EntitySquirrel) entity;
        Pose now = squirrel.appearance()
            .pose();
        Pose before = squirrel.appearance()
            .poseBefore();
        float blend = squirrel.appearance()
            .blend(partialTicks);
        float climbing = mix(before.climbing(), now.climbing(), blend);
        if (climbing > 0 && entity.deathTime == 0) {
            float down = mix(before == Pose.CLIMB_DOWN, now == Pose.CLIMB_DOWN, blend);
            float turn = MathHelper.wrapAngleTo180_float(
                squirrel.appearance()
                    .trunkYaw() - yaw);
            GL11.glTranslatef(0, climbing * entity.height / 2, 0);
            GL11.glRotatef(180 - yaw - turn * climbing, 0, 1, 0);
            GL11.glTranslatef(0, 0, -climbing * (float) squirrel.barkDistance());
            GL11.glRotatef(90 * climbing, 1, 0, 0);
            GL11.glRotatef(180 * down, 0, 1, 0);
            return;
        }
        super.rotateCorpse(entity, age, yaw, partialTicks);
        if (now == Pose.LEAP) {
            float pitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
            GL11.glTranslatef(0, entity.height / 2, 0);
            GL11.glRotatef(-pitch * blend, 1, 0, 0);
            GL11.glTranslatef(0, -entity.height / 2, 0);
        }
    }

    private static float mix(boolean before, boolean now, float blend) {
        return (before ? 1 - blend : 0) + (now ? blend : 0);
    }
}
