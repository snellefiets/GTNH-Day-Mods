package com.snellefiets.dayblocklabels.label;

import net.minecraft.nbt.NBTTagCompound;

/** Writes an inscription into the entry of its label and reads it again. The names are stored in the save. */
final class InscriptionStorage {

    private static final String INSCRIPTION = "Inscription";
    private static final String NAME = "Name";
    private static final String LABELS = "Labels";
    private static final String TAGS = "Tags";

    private InscriptionStorage() {}

    /** An empty one leaves no trace. */
    static void write(Inscription inscription, NBTTagCompound label) {
        if (inscription.isEmpty()) return;
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString(NAME, inscription.name());
        TextListStorage.write(nbt, LABELS, inscription.textLabels());
        TextListStorage.write(nbt, TAGS, inscription.tags());
        label.setTag(INSCRIPTION, nbt);
    }

    static Inscription read(NBTTagCompound label) {
        Inscription inscription = new Inscription();
        NBTTagCompound nbt = label.getCompoundTag(INSCRIPTION);
        inscription.setName(nbt.getString(NAME));
        for (String textLabel : TextListStorage.read(nbt, LABELS)) inscription.addTextLabel(textLabel);
        for (String tag : TextListStorage.read(nbt, TAGS)) inscription.addTag(tag);
        return inscription;
    }
}
