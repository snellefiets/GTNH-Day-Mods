package com.snellefiets.daywaterflows.mixin;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.snellefiets.daywaterflows.display.HeadUnderLiquid;

/** Asked every tick for everything that lives, on both sides. */
@Mixin(Entity.class)
abstract class MixinEntity {

    /** There is no event for it that comes before the damage and keeps the air full. */
    @Inject(method = "isInsideOfMaterial", at = @At("RETURN"), cancellable = true)
    private void daywaterflows$headUnderLiquid(Material material, CallbackInfoReturnable<Boolean> cir) {
        boolean before = cir.getReturnValueZ();
        boolean after = HeadUnderLiquid.isInside((Entity) (Object) this, material, before);
        if (after != before) {
            cir.setReturnValue(after);
        }
    }
}
