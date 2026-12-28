package com.snellefiets.daywaterflows.flow;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daywaterflows.DayWaterFlows;

/** Reads and writes the {@link WorldFlowState} of a world that is not open right now, exactly like Minecraft itself. */
public final class WorldFlowFile {

    private static final String CONTENTS = "data";

    private WorldFlowFile() {}

    private static Path path(File worldFolder) {
        return worldFolder.toPath()
            .resolve("data")
            .resolve(DayWaterFlows.MOD_ID + ".dat");
    }

    /** If the mod has never been there, it is empty. */
    public static WorldFlowState read(File worldFolder) throws IOException {
        WorldFlowState state = new WorldFlowState(DayWaterFlows.MOD_ID);
        Path file = path(worldFolder);
        if (Files.exists(file)) {
            try (InputStream stream = Files.newInputStream(file)) {
                state.readFromNBT(
                    CompressedStreamTools.readCompressed(stream)
                        .getCompoundTag(CONTENTS));
            }
        }
        return state;
    }

    /** First beside it and then into its place. If something goes wrong in the process, the old file stays whole. */
    public static void write(File worldFolder, WorldFlowState state) throws IOException {
        NBTTagCompound contents = new NBTTagCompound();
        state.writeToNBT(contents);
        NBTTagCompound outer = new NBTTagCompound();
        outer.setTag(CONTENTS, contents);
        Path file = path(worldFolder);
        Path beside = file.resolveSibling(file.getFileName() + "_new");
        Files.createDirectories(file.getParent());
        try (OutputStream stream = Files.newOutputStream(beside)) {
            CompressedStreamTools.writeCompressed(outer, stream);
        }
        Files.move(beside, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
