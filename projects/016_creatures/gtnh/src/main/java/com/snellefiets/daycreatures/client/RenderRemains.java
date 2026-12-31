package com.snellefiets.daycreatures.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.place.EntityRemains;

/** Draws a tuft of fur and next to it a few small bones. The less is left, the smaller is the fur. */
public final class RenderRemains extends Render {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        DayCreatures.MOD_ID,
        "textures/entity/remains.png");
    private static final float PIXEL = 1 / 16F;
    private static final float SCALE = 0.7F;
    /** So small the fur gets before it is gone. */
    private static final float SMALLEST = 0.4F;
    private static final int FOX = 0xC4682E;
    private static final int DEER = 0xB27240;
    private static final int HARE = 0x9A7448;
    private static final int HEDGEHOG = 0x6E543C;
    private static final int OTTER = 0x6B4A30;
    private static final int SQUIRREL = 0xA0562A;

    private final ModelRenderer fur;
    private final ModelRenderer bones;

    /** The numbers have to match art/draw_remains.py. */
    public RenderRemains() {
        ModelBase model = new ModelBase() {};
        model.textureWidth = 32;
        model.textureHeight = 16;
        fur = new ModelRenderer(model);
        fur.setTextureOffset(0, 0)
            .addBox(-3, -1, -2.5F, 6, 1, 5);
        fur.setTextureOffset(0, 6)
            .addBox(-1.5F, -2, -1, 3, 1, 3);
        bones = new ModelRenderer(model);
        // Side by side, one of them longer than the other
        bones.setTextureOffset(12, 6)
            .addBox(3.6F, -1, -2, 1, 1, 4);
        bones.setTextureOffset(22, 6)
            .addBox(5.2F, -1, -1, 1, 1, 3);
        shadowSize = 0;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityRemains remains = (EntityRemains) entity;
        bindEntityTexture(entity);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(180 - entity.rotationYaw, 0, 1, 0);
        GL11.glScalef(-SCALE, -SCALE, SCALE);
        bones.render(PIXEL);
        dye(colour(remains.species()));
        // The model keeps the size it was drawn with first, so it has to be scaled out here
        float size = SMALLEST + (1 - SMALLEST) * remains.left();
        GL11.glScalef(size, size, size);
        fur.render(PIXEL);
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glPopMatrix();
    }

    private static int colour(Species species) {
        return switch (species) {
            case DEER -> DEER;
            case FOX -> FOX;
            case HARE -> HARE;
            case HEDGEHOG -> HEDGEHOG;
            case OTTER -> OTTER;
            default -> SQUIRREL;
        };
    }

    private static void dye(int colour) {
        GL11.glColor4f((colour >> 16 & 255) / 255F, (colour >> 8 & 255) / 255F, (colour & 255) / 255F, 1);
    }
}
