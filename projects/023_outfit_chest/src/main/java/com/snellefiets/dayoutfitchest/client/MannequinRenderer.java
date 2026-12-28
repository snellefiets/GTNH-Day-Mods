package com.snellefiets.dayoutfitchest.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import com.snellefiets.dayoutfitchest.DayOutfitChest;

import cpw.mods.fml.client.registry.RenderingRegistry;

/** Draws the dummy like a zombie, so it can wear whatever a zombie can wear, armor of other mods included. */
public final class MannequinRenderer extends RenderBiped {

    private static final ResourceLocation WOOD = new ResourceLocation(
        DayOutfitChest.MOD_ID,
        "textures/entity/mannequin.png");
    private static final float NO_SHADOW = 0;

    private MannequinRenderer() {
        super(new ModelBiped(), NO_SHADOW);
    }

    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(Mannequin.class, new MannequinRenderer());
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLiving mannequin) {
        return WOOD;
    }
}
