package com.snellefiets.daylib.tickbreak.client;

import java.lang.reflect.Field;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.Timer;

import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * Private fields of Minecraft without which the game cannot be stopped cleanly. The second name is the one in the pack.
 */
final class GameInternals {

    private static final Field CLIENT_PAUSED = ReflectionHelper
        .findField(Minecraft.class, "isGamePaused", "field_71445_n");
    private static final Field SERVER_PAUSED = ReflectionHelper
        .findField(IntegratedServer.class, "isGamePaused", "field_71348_o");
    private static final Field TIMER = ReflectionHelper.findField(Minecraft.class, "timer", "field_71428_T");
    private static final Field LEFT_CLICK_COUNTER = ReflectionHelper
        .findField(Minecraft.class, "leftClickCounter", "field_71429_W");

    private GameInternals() {}

    /** For one client tick. Minecraft works it out again in every frame. */
    static void pauseClient(Minecraft mc) {
        try {
            CLIENT_PAUSED.setBoolean(mc, true);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The server believes that it was paused before. Otherwise it would save the whole world for every new pause. */
    static void rememberPause(MinecraftServer server) {
        try {
            SERVER_PAUSED.setBoolean(server, true);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    static Timer timer(Minecraft mc) {
        try {
            return (Timer) TIMER.get(mc);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Whoever still holds the left mouse button goes on mining. Minecraft wants a new click after every window. */
    static void allowMining(Minecraft mc) {
        try {
            LEFT_CLICK_COUNTER.setInt(mc, 0);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
