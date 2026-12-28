package com.snellefiets.daylib.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.MapStorage;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.Stage;

class ProgressDataTest {

    private static final UUID ANNA = new UUID(1, 2);
    private static final UUID BEN = new UUID(-3, 4);

    private static ProgressData data() {
        return new ProgressData("test");
    }

    private static NBTTagCompound saved(ProgressData data) {
        NBTTagCompound tag = new NBTTagCompound();
        data.writeToNBT(tag);
        return tag;
    }

    @Test
    void askingCreatesNoFile() {
        MapStorage storage = new MapStorage(null);
        assertNull(ProgressData.find(storage));
        assertNull(ProgressData.find(storage));
        ProgressData.of(storage)
            .reached(ANNA, Stage.LV);
        assertEquals(
            Stage.LV,
            ProgressData.find(storage)
                .stage(ANNA));
    }

    @Test
    void everythingSurvivesSaving() {
        ProgressData before = data();
        before.reached(ANNA, Stage.MV);
        before.homes(ANNA).places.add(new Homes.Place(12.5, -80.25, 4000, 60));
        before.homes(BEN).places.add(new Homes.Place(900, 700, 20, 0));
        ProgressData after = data();
        after.readFromNBT(saved(before));
        assertEquals(Stage.MV, after.stage(ANNA));
        assertEquals(Stage.STONE, after.stage(BEN));
        Homes.Place place = after.homes(ANNA).places.get(0);
        assertEquals(12.5, place.x);
        assertEquals(-80.25, place.z);
        assertEquals(4000, place.seconds);
        assertEquals(60, place.away);
        assertEquals(1, after.homes(BEN).places.size());
    }

    @Test
    void aStageWithoutAHomeIsSavedToo() {
        ProgressData before = data();
        before.reached(ANNA, Stage.STEAM);
        ProgressData after = data();
        after.readFromNBT(saved(before));
        assertEquals(Stage.STEAM, after.stage(ANNA));
    }

    @Test
    void mergingKeepsTheHigherStageAndTheLongerTime() {
        ProgressData old = data();
        old.reached(ANNA, Stage.LV);
        old.homes(ANNA).places.add(new Homes.Place(0, 0, 5000, 0));
        old.homes(ANNA).places.add(new Homes.Place(500, 0, 10, 0));
        ProgressData now = data();
        now.reached(ANNA, Stage.STEAM);
        now.homes(ANNA).places.add(new Homes.Place(10, 0, 100, 0));
        now.homes(ANNA).places.add(new Homes.Place(510, 0, 2000, 0));
        now.merge(saved(old));
        now.merge(saved(old));
        assertEquals(Stage.LV, now.stage(ANNA));
        assertEquals(2, now.homes(ANNA).places.size());
        assertTrue(now.isHomeWithin(5, 0, 0));
        assertTrue(now.isHomeWithin(5, 510, 0));
        assertFalse(now.isHomeWithin(5, 250, 0));
    }

    @Test
    void mergingNeverTakesAStageAway() {
        ProgressData old = data();
        old.reached(ANNA, Stage.STEAM);
        ProgressData now = data();
        now.reached(ANNA, Stage.HV);
        now.merge(saved(old));
        assertEquals(Stage.HV, now.stage(ANNA));
    }
}
