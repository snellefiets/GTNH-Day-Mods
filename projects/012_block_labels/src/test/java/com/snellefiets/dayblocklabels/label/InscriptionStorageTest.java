package com.snellefiets.dayblocklabels.label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import org.junit.jupiter.api.Test;

class InscriptionStorageTest {

    @Test
    void everythingComesBack() {
        Inscription before = new Inscription();
        before.setName("Armor Chest");
        before.addTextLabel("Storage");
        before.addTextLabel("Third Floor");
        before.addTag("armor");
        NBTTagCompound nbt = new NBTTagCompound();
        InscriptionStorage.write(before, nbt);

        Inscription after = InscriptionStorage.read(nbt);
        assertEquals(before.name(), after.name());
        assertEquals(before.textLabels(), after.textLabels());
        assertEquals(before.tags(), after.tags());
    }

    @Test
    void emptyOneLeavesNoTrace() {
        NBTTagCompound nbt = new NBTTagCompound();
        InscriptionStorage.write(new Inscription(), nbt);
        assertTrue(nbt.hasNoTags());
    }

    @Test
    void labelFromAnOlderVersionHasNone() {
        assertTrue(
            InscriptionStorage.read(new NBTTagCompound())
                .isEmpty());
    }

    @Test
    void wholeLabelComesBackWithItsInscription() {
        Label before = new Label(3, 7, 0);
        before.inscription()
            .setName("Tree Farm");
        Label after = LabelStorage.read(LabelStorage.write(before));
        assertEquals(
            "Tree Farm",
            after.inscription()
                .name());
        assertEquals(7, after.position());
    }

    @Test
    void tooMuchInTheSaveIsCut() {
        NBTTagList words = new NBTTagList();
        for (int i = 0; i < 1000; i++) words.appendTag(new NBTTagString("word " + i));
        NBTTagCompound inscription = new NBTTagCompound();
        inscription.setTag("Labels", words);
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setTag("Inscription", inscription);
        assertEquals(
            Inscription.MAX_WORDS,
            InscriptionStorage.read(nbt)
                .textLabels()
                .size());
    }
}
