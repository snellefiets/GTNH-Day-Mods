package com.snellefiets.daycreatures;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Animals for plain Minecraft. There is nothing to start here: Minecraft asks for them itself, see the package
 * {@code hook}.
 */
public final class DayCreatures {

    /** The name is stored in every saved world, it must never change. */
    public static final String MOD_ID = "daycreaturesmc";
    public static final Logger LOG = LoggerFactory.getLogger("Day Creatures MC");

    private DayCreatures() {}

    /** The name of something that belongs to this mod. */
    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }
}
