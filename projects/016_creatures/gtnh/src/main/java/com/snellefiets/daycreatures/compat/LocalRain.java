package com.snellefiets.daycreatures.compat;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/** Whether it rains at a place. In Minecraft it rains everywhere at once, with Day Weather only under a cloud. */
public final class LocalRain {

    private static final DayWeatherRain DAY_WEATHER = DayWeatherRain.find();

    private LocalRain() {}

    public static boolean isFalling(World world, double x, double z) {
        return DAY_WEATHER == null ? world.isRaining() : DAY_WEATHER.isFalling(world, x, z);
    }

    /** Also if there is a roof above. */
    public static boolean isFallingOn(Entity entity) {
        return isFalling(entity.worldObj, entity.posX, entity.posZ);
    }
}
