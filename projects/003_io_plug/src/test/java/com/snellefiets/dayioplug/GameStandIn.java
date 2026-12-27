package com.snellefiets.dayioplug;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;

import net.minecraft.init.Bootstrap;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.IFMLSidedHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.FMLRelaunchLog;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import sun.misc.Unsafe;

/** Makes the blocks, items and fluids of Minecraft available to a test, without starting the game. */
public final class GameStandIn {

    private GameStandIn() {}

    /** Any number of calls, only the first one does anything. */
    public static void start() {
        // Forge asks for every block which mod is currently loading. The real Loader would need the launcher
        ReflectionHelper.setPrivateValue(Loader.class, null, emptyLoader(), "instance");
        ReflectionHelper
            .setPrivateValue(FMLCommonHandler.class, FMLCommonHandler.instance(), serverSide(), "sidedDelegate");
        // Its log refuses to write without knowing the side
        ReflectionHelper.setPrivateValue(FMLRelaunchLog.class, null, Side.SERVER, "side");
        Bootstrap.func_151354_b();
    }

    /** ModularUI asks whether this is a client or a server. */
    private static IFMLSidedHandler serverSide() {
        return (IFMLSidedHandler) Proxy.newProxyInstance(
            GameStandIn.class.getClassLoader(),
            new Class<?>[] { IFMLSidedHandler.class },
            (self, method, arguments) -> method.getReturnType() == Side.class ? Side.SERVER : null);
    }

    private static Loader emptyLoader() {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return (Loader) ((Unsafe) field.get(null)).allocateInstance(Loader.class);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }
}
