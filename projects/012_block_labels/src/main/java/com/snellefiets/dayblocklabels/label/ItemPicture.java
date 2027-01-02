package com.snellefiets.dayblocklabels.label;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

/** An item that is only good for looking at. */
public final class ItemPicture {

    /** It does not keep more extra data than this. Otherwise every loading of the chunk would get slow. */
    static final int MAX_BYTES = 8 * 1024;

    private ItemPicture() {}

    /** @return a copy, the original stays as it is */
    public static ItemStack of(ItemStack stack) {
        ItemStack picture = stack.copy();
        picture.stackSize = 1;
        if (picture.hasTagCompound() && isLargerThan(picture.getTagCompound(), MAX_BYTES)) picture.setTagCompound(null);
        return picture;
    }

    /** Stopping as soon as it is too much saves the most with full backpacks. */
    private static boolean isLargerThan(NBTTagCompound nbt, int bytes) {
        int[] remaining = { bytes };
        try (DataOutputStream counter = new DataOutputStream(new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                if (--remaining[0] < 0) throw new IOException("too large");
            }

            @Override
            public void write(byte[] b, int offset, int count) throws IOException {
                remaining[0] -= count;
                if (remaining[0] < 0) throw new IOException("too large");
            }
        })) {
            CompressedStreamTools.write(nbt, counter);
            return false;
        } catch (IOException tooLarge) {
            return true;
        }
    }
}
