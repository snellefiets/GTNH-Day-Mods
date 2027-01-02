package com.snellefiets.dayblocklabels.label;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.common.util.Constants;

/** Lists of texts in the save. */
final class TextListStorage {

    private TextListStorage() {}

    static void write(NBTTagCompound nbt, String key, List<String> texts) {
        NBTTagList list = new NBTTagList();
        for (String text : texts) list.appendTag(new NBTTagString(text));
        nbt.setTag(key, list);
    }

    /** @return empty if there is none */
    static List<String> read(NBTTagCompound nbt, String key) {
        NBTTagList list = nbt.getTagList(key, Constants.NBT.TAG_STRING);
        List<String> texts = new ArrayList<>(list.tagCount());
        for (int i = 0; i < list.tagCount(); i++) texts.add(list.getStringTagAt(i));
        return texts;
    }
}
