package com.snellefiets.daywaterflows.mixin;

import net.minecraft.block.BlockPistonBase;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.snellefiets.daywaterflows.displacement.CurrentAction;

@Mixin(BlockPistonBase.class)
abstract class MixinBlockPistonBase {

    /** It first deletes the liquid in front of it and then places its block, see {@link CurrentAction#PISTON}. */
    @WrapMethod(method = "onBlockEventReceived")
    private boolean daywaterflows$pistonWorks(World world, int x, int y, int z, int eventId, int value,
        Operation<Boolean> piston) {
        CurrentAction.PISTON.begin(world);
        try {
            return piston.call(world, x, y, z, eventId, value);
        } finally {
            CurrentAction.PISTON.end(world);
        }
    }
}
