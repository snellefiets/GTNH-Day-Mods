package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** All that Minecraft has to know to draw one of our creatures. */
final class Picture extends EntityRenderState {

    Identifier texture;
    /** Around the point where the creature is. {@code null} if there is nothing to see. */
    Mesh mesh;
    int overlay = OverlayTexture.NO_OVERLAY;
    boolean isTranslucent;
    float shadow;
}
