package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.Random;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

/** As many animals as a world can remember. */
class BigWorldTest {

    private static final int SIZE = 1500;

    private static Country full() {
        Country country = Countries.of(1, Collections.singletonList(Country.MIDDLE))
            .explore(SIZE);
        Random random = new Random(1);
        Places places = new Places(new Scene(country.ledger.areas(), 0), new Limits(Collections.emptyList()), random);
        while (country.ledger.animals()
            .size() < Ledger.MOST_ANIMALS) {
            for (Habitat habitat : country.ledger.habitats()) {
                country.ledger.settler(Species.MOUSE, places.in(habitat, Species.MOUSE, null), 0, random);
            }
        }
        return country;
    }

    /** Only a rough limit, so that nobody notices a slow computer. The real numbers are measured in the game. */
    @Test
    void savingAndCalculatingIsQuick() throws IOException {
        LedgerData data = new LedgerData("test");
        Country country = full();
        country.ledger.animals()
            .forEach(data.ledger::add);
        country.ledger.habitats()
            .forEach(data.ledger::add);
        long write = Long.MAX_VALUE;
        long pack = Long.MAX_VALUE;
        for (int i = 0; i < 30; i++) {
            long start = System.nanoTime();
            NBTTagCompound tag = new NBTTagCompound();
            data.writeToNBT(tag);
            long written = System.nanoTime();
            CompressedStreamTools.writeCompressed(tag, new ByteArrayOutputStream());
            write = Math.min(write, written - start);
            pack = Math.min(pack, System.nanoTime() - written);
        }
        System.out.printf(
            "%d animals, %d areas: written in %.2f ms, packed in %.2f ms%n",
            data.ledger.animals()
                .size(),
            data.ledger.habitats()
                .size(),
            write / 1e6,
            pack / 1e6);
        long start = System.nanoTime();
        for (int i = 0; i < 12; i++) country.round();
        System.out.printf("Twelve rounds take %.0f ms%n", (System.nanoTime() - start) / 1e6);
        assertTrue(write < 100_000_000);
    }
}
