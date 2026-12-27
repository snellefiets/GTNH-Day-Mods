package com.snellefiets.daylightball;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Client only: gives everyone who dives with the ball in the hand an {@link UnderwaterLight}. On land Angelica does
 * this.
 */
public final class DiverLights {

    private static final boolean HAS_OFFHAND = Loader.isModLoaded("backhand");

    private final Map<EntityPlayer, UnderwaterLight> lights = new IdentityHashMap<>();
    private World world;

    @SubscribeEvent
    public void afterTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        World currentWorld = Minecraft.getMinecraft().theWorld;
        if (currentWorld != world) changeWorld(currentWorld);
        if (world == null) return;
        turnOffUnused();
        followDivers();
    }

    /** The lights need no turning off here, Angelica forgets them by itself when a world is left. */
    private void changeWorld(World newWorld) {
        lights.clear();
        world = newWorld;
    }

    private void turnOffUnused() {
        Iterator<Map.Entry<EntityPlayer, UnderwaterLight>> entries = lights.entrySet()
            .iterator();
        while (entries.hasNext()) {
            Map.Entry<EntityPlayer, UnderwaterLight> entry = entries.next();
            EntityPlayer player = entry.getKey();
            if (world.playerEntities.contains(player) && divesWithBall(player)) continue;
            entry.getValue()
                .turnOff();
            entries.remove();
        }
    }

    private void followDivers() {
        for (EntityPlayer player : world.playerEntities) {
            if (!divesWithBall(player)) continue;
            lights.computeIfAbsent(player, UnderwaterLight::new)
                .follow(player);
        }
    }

    /** Head in water, exactly then Angelica turns off the light in the hand. */
    private static boolean divesWithBall(EntityPlayer player) {
        return !player.isDead && (isBall(player.getHeldItem()) || HAS_OFFHAND && isBall(Offhand.of(player)))
            && player.isInsideOfMaterial(Material.water);
    }

    private static boolean isBall(ItemStack stack) {
        return stack != null && stack.getItem() == DayLightBallItems.lightBall;
    }
}
