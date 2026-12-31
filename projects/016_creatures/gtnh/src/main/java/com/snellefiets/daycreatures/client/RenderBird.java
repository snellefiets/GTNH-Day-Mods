package com.snellefiets.daycreatures.client;

import java.util.Locale;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.bird.BirdKind;
import com.snellefiets.daycreatures.bird.BirdPose;
import com.snellefiets.daycreatures.bird.EntityWinged;

/** Draws one kind of bird. */
public final class RenderBird extends RenderLiving {

    /** Part of its width. */
    private static final float SHADOW = 0.6F;

    private final BirdShape shape;
    private final ResourceLocation texture;
    /** With its eyes closed, if one can see that. */
    private final ResourceLocation asleep;

    public RenderBird(BirdKind kind) {
        super(new ModelBird(BirdShape.of(kind)), kind.width * SHADOW);
        shape = BirdShape.of(kind);
        texture = texture(shape.name());
        asleep = shape == BirdShape.OWL ? texture("owl_asleep") : texture;
    }

    static ResourceLocation texture(String name) {
        return new ResourceLocation(DayCreatures.MOD_ID, "textures/entity/" + name.toLowerCase(Locale.ROOT) + ".png");
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityWinged) entity).getPose() == BirdPose.SLEEP ? asleep : texture;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        GL11.glScalef(shape.scale, shape.scale, shape.scale);
    }
}
