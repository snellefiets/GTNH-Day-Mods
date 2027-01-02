package com.snellefiets.dayblocklabels.label;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

/** Writes a label into the save and reads it again. */
final class LabelStorage {

    // These names are stored in the save and never change, otherwise old labels lose their settings
    private static final String SIDE = "Seite";
    private static final String POSITION = "Position";
    private static final String FACING = "Blick";
    private static final String SIZE = "Groesse";
    private static final String ROTATION = "Drehung";
    private static final String WOOD = "Holz";
    private static final String ITEMS = "Items";

    private LabelStorage() {}

    static NBTTagCompound write(Label label) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setByte(SIDE, (byte) label.side);
        nbt.setByte(POSITION, (byte) label.position());
        nbt.setByte(FACING, (byte) label.facing);
        nbt.setByte(SIZE, (byte) label.size());
        nbt.setByte(ROTATION, (byte) label.rotation());
        nbt.setByte(WOOD, (byte) label.wood());
        NBTTagList list = new NBTTagList();
        for (ItemStack item : label.items()) list.appendTag(item.writeToNBT(new NBTTagCompound()));
        nbt.setTag(ITEMS, list);
        InscriptionStorage.write(label.inscription(), nbt);
        return nbt;
    }

    /** @return {@code null} if the entry cannot be right */
    static Label read(NBTTagCompound nbt) {
        int side = nbt.getByte(SIDE);
        int position = nbt.getByte(POSITION);
        if (side < 0 || side >= BlockFace.SIDES || position < 0 || position >= Label.POSITIONS) return null;
        Label label = new Label(side, position, nbt.getByte(FACING) & 3);
        // Labels from version 0.1.0 do not have these three yet
        if (nbt.hasKey(SIZE)) label.setSize(limited(nbt.getByte(SIZE), Label.SIZES));
        label.setRotation(nbt.getByte(ROTATION) & 3);
        label.setWood(limited(nbt.getByte(WOOD), Label.WOOD_TYPES));
        label.setInscription(InscriptionStorage.read(nbt));
        readItems(label, nbt.getTagList(ITEMS, Constants.NBT.TAG_COMPOUND));
        return label;
    }

    private static void readItems(Label label, NBTTagList list) {
        List<ItemStack> items = label.items();
        for (int i = 0; i < Math.min(list.tagCount(), LabelLayout.MAX_ITEMS); i++) {
            // If the item no longer exists, the result is null. Without one, the line remains
            ItemStack item = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
            if (item != null) items.add(item);
        }
    }

    private static int limited(int value, int count) {
        return Math.max(0, Math.min(count - 1, value));
    }
}
