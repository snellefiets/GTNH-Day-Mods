package com.snellefiets.daycreatures.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import net.minecraft.world.World;

import com.snellefiets.daycreatures.DayCreatures;

import cpw.mods.fml.common.Loader;

/** The rain of Day Weather. It is called by name, so this mod can be built without the other one. */
final class DayWeatherRain {

    private static final String DAY_WEATHER = "dayweather";
    private static final String RAIN = "com.snellefiets.dayweather.api.Rain";

    private final MethodHandle isFallingAt;

    private DayWeatherRain(MethodHandle isFallingAt) {
        this.isFallingAt = isFallingAt;
    }

    /** Null if that mod is missing or so old that it leaves the rain to Minecraft. */
    static DayWeatherRain find() {
        if (!Loader.isModLoaded(DAY_WEATHER)) return null;
        try {
            Class<?> rain = Class.forName(RAIN);
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            MethodHandle at = lookup
                .findStatic(rain, "at", MethodType.methodType(rain, World.class, double.class, double.class));
            MethodHandle isFalling = lookup.findVirtual(rain, "isFalling", MethodType.methodType(boolean.class));
            return new DayWeatherRain(MethodHandles.filterReturnValue(at, isFalling));
        } catch (ReflectiveOperationException e) {
            DayCreatures.LOG.info("This version of Day Weather leaves the rain to Minecraft");
            return null;
        }
    }

    boolean isFalling(World world, double x, double z) {
        try {
            return (boolean) isFallingAt.invokeExact(world, x, z);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Day Weather could not say whether it rains", e);
        }
    }
}
