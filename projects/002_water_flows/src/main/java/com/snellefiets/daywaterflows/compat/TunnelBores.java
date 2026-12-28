package com.snellefiets.daywaterflows.compat;

import java.util.Collections;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.minecart.MinecartUpdateEvent;

import com.snellefiets.daywaterflows.flow.CallStack;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * The tunnel bore of Railcraft takes water for hard rock: it drills it away, and if more follows, it stops in front of
 * it. For the bore, and only for it, water is therefore like air. It leaves it alone and drives through.
 */
public final class TunnelBores {

    private static final String BORE_CLASS = "mods.railcraft.common.carts.EntityTunnelBore";
    private static final Set<String> NAMES = Collections.singleton(BORE_CLASS);

    /** Since its report in this tick one may be calculating. Only then the look into the call stack is worth it. */
    private static boolean underway;

    /** Forge reports every minecart shortly before the bore checks what is in front of it. */
    @SubscribeEvent
    public void onMinecart(MinecartUpdateEvent event) {
        World world = event.minecart.worldObj;
        if (!world.isRemote && event.minecart.getClass()
            .getName()
            .equals(BORE_CLASS)) {
            underway = true;
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        underway = false;
    }

    /** Is a bore asking here right now whether the place is free? */
    public static boolean isFree(IBlockAccess world, Block block) {
        return underway && world instanceof World
            && LiquidFlow.of((World) world) != null
            && FlowingLiquids.of(block) != null
            && CallStack.contains(NAMES);
    }
}
