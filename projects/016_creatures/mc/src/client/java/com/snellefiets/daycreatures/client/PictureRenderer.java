package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.snellefiets.daycreatures.DayCreatures;

/** The only place that hands something over to Minecraft to be drawn. */
abstract class PictureRenderer<T extends Entity> extends EntityRenderer<T, Picture> {

    PictureRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    static Identifier texture(String name) {
        return DayCreatures.id("textures/entity/" + name + ".png");
    }

    /** Fills in what it looks like right now. */
    abstract void paint(T entity, Picture picture, float partialTicks);

    @Override
    public final Picture createRenderState() {
        return new Picture();
    }

    @Override
    public final void extractRenderState(T entity, Picture picture, float partialTicks) {
        super.extractRenderState(entity, picture, partialTicks);
        picture.mesh = null;
        if (!picture.isInvisible) paint(entity, picture, partialTicks);
    }

    @Override
    protected final float getShadowRadius(Picture picture) {
        return picture.shadow;
    }

    @Override
    public final void submit(Picture picture, PoseStack place, SubmitNodeCollector out, CameraRenderState camera) {
        Mesh mesh = picture.mesh;
        if (mesh != null) {
            RenderType type = picture.isTranslucent ? RenderTypes.entityTranslucent(picture.texture)
                : RenderTypes.entityCutout(picture.texture);
            int light = picture.lightCoords;
            int overlay = picture.overlay;
            out.submitCustomGeometry(place, type, (at, corners) -> mesh.draw(at, corners, light, overlay));
        }
        super.submit(picture, place, out, camera);
    }
}
