package com.snellefiets.daycreatures.life;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.IThreadedFileIO;

import com.snellefiets.daycreatures.DayCreatures;

/** Writes what the world remembers without holding up the game, the same way Minecraft writes its chunks. */
final class LedgerFile implements IThreadedFileIO {

    private final File file;
    private final NBTTagCompound content;

    LedgerFile(File file, NBTTagCompound content) {
        this.file = file;
        this.content = content;
    }

    /** @return is there more to write? */
    @Override
    public boolean writeNextIO() {
        // If the game crashes now, the old file is still there
        File fresh = new File(file.getPath() + "_new");
        try {
            try (OutputStream out = new FileOutputStream(fresh)) {
                CompressedStreamTools.writeCompressed(content, out);
            }
            Files.move(fresh.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException failed) {
            DayCreatures.LOG.error("Could not save the animals this world remembers to {}", file, failed);
        }
        return false;
    }
}
