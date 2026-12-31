package com.snellefiets.daycreatures;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

/** The pictures, sounds and names in our jar. Without Fabric API nobody else tells Minecraft about them. */
public final class OurPack {

    private static final String TITLE = "Day Creatures MC";

    private OurPack() {}

    public static void addTo(Consumer<Pack> found) {
        Path jar = FabricLoader.getInstance()
            .getModContainer(DayCreatures.MOD_ID)
            .orElseThrow()
            .getRootPaths()
            .getFirst();
        PackLocationInfo info = new PackLocationInfo(
            DayCreatures.MOD_ID,
            Component.literal(TITLE),
            PackSource.BUILT_IN,
            Optional.empty());
        // Always on, and other packs may lie above it
        PackSelectionConfig selection = new PackSelectionConfig(true, Pack.Position.BOTTOM, false);
        Pack ours = Pack.readMetaAndCreate(
            info,
            new PathPackResources.PathResourcesSupplier(jar),
            PackType.CLIENT_RESOURCES,
            selection);
        if (ours != null) found.accept(ours);
    }
}
