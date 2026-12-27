package com.snellefiets.daylift.client;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.platform.EntityPlatform;
import com.snellefiets.daylift.platform.ShownRide;

/** Draws the platform, turned like on its way. Without a shadow. */
public class RenderPlatform extends Render {

    private static final ResourceLocation PICTURE = new ResourceLocation(
        DayLift.MOD_ID,
        "textures/entity/platform.png");

    private final ModelPlatform model = new ModelPlatform();

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTick) {
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        // In the model the rail is in the north, so the minecart points south. That is 0 degrees
        GL11.glRotatef(-yaw, 0.0F, 1.0F, 0.0F);
        // Models are upside down in Minecraft
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        bindEntityTexture(entity);
        ShownRide ride = ((EntityPlatform) entity).shownRide();
        model.draw(ride.isOnWall());
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return PICTURE;
    }
}
