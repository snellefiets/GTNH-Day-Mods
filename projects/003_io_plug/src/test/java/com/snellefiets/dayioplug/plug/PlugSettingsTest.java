package com.snellefiets.dayioplug.plug;

import static com.snellefiets.dayioplug.device.Content.FLUID;
import static com.snellefiets.dayioplug.device.Content.ITEMS;
import static com.snellefiets.dayioplug.device.Mode.INPUT;
import static com.snellefiets.dayioplug.device.Mode.OUTPUT;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import com.snellefiets.dayioplug.device.Content;
import com.snellefiets.dayioplug.device.Mode;
import com.snellefiets.dayioplug.device.TestDevice;

class PlugSettingsTest {

    private final PlugSettings settings = new PlugSettings();

    // region First choice

    @Test
    void newPlugOnMachineTakesFirstInput() {
        assertTrue(settings.isNew());
        assertTrue(settings.adapt(TestDevice.machine("machine", 2, 3)));
        check(ITEMS, INPUT, 1, 0);
        assertFalse(settings.isNew());
    }

    @Test
    void newPlugOnDeviceThatOnlyGivesTakesFirstOutput() {
        assertTrue(settings.adapt(TestDevice.machine("output bus", 0, 4)));
        check(ITEMS, OUTPUT, 1, 0);
    }

    @Test
    void newPlugOnTankTakesFluid() {
        assertTrue(
            settings.adapt(
                TestDevice.machine("tank", 0, 0)
                    .withTanks(true, 1)));
        check(FLUID, INPUT, 1, 0);

        PlugSettings other = new PlugSettings();
        assertTrue(
            other.adapt(
                TestDevice.machine("source", 0, 0)
                    .withTanks(false, 2)));
        assertEquals(FLUID, other.content());
        assertEquals(OUTPUT, other.mode());
    }

    /** The check may still find an input, then Output would be the wrong choice. */
    @Test
    void newPlugWaitsWhileTheDeviceIsBeingChecked() {
        assertFalse(
            settings.adapt(
                TestDevice.machine("machine", 0, 1)
                    .beingChecked()));
        assertTrue(settings.isNew());
        assertEquals(-1, settings.index());
    }

    /** If there is an input already, nothing better can come. */
    @Test
    void newPlugDoesNotWaitIfAnInputIsKnown() {
        assertTrue(
            settings.adapt(
                TestDevice.machine("machine", 1, 0)
                    .beingChecked()));
        check(ITEMS, INPUT, 1, 0);
    }

    @Test
    void deviceWithNothingLeavesThePlugNew() {
        assertFalse(settings.adapt(TestDevice.machine("nothing", 0, 0)));
        assertTrue(settings.isNew());
    }

    // endregion
    // region Replaced device

    @Test
    void replacedDeviceKeepsContentModeAndNumber() {
        TestDevice before = TestDevice.machine("before", 2, 3);
        settings.adapt(before);
        assertTrue(settings.chooseMode(before, OUTPUT));
        assertTrue(settings.chooseNumber(before, 3));
        check(ITEMS, OUTPUT, 3, 4);

        TestDevice after = TestDevice.machine("after", 5, 3);
        assertFalse(settings.matches(after));
        assertFalse(settings.worksOn(after));
        assertTrue(settings.adapt(after));
        // The same number is another slot there
        check(ITEMS, OUTPUT, 3, 7);
        assertTrue(settings.worksOn(after));
    }

    @Test
    void replacedDeviceWithoutThisNumberServesNothingButRemembersIt() {
        TestDevice before = TestDevice.machine("before", 4, 0);
        settings.adapt(before);
        settings.chooseNumber(before, 4);

        TestDevice small = TestDevice.machine("small", 2, 0);
        assertTrue(settings.adapt(small));
        check(ITEMS, INPUT, 4, -1);
        assertFalse(settings.worksOn(small));
        assertEquals(4, settings.number(small));

        assertTrue(settings.adapt(before));
        check(ITEMS, INPUT, 4, 3);
        assertTrue(settings.worksOn(before));
    }

    @Test
    void replacedDeviceIsWaitedForWhileItIsBeingChecked() {
        TestDevice before = TestDevice.machine("before", 4, 0);
        settings.adapt(before);
        settings.chooseNumber(before, 4);
        assertFalse(
            settings.adapt(
                TestDevice.machine("after", 2, 0)
                    .beingChecked()));
        assertEquals("before", settings.type());
    }

    // endregion
    // region Choosing

    @Test
    void numberThatDoesNotExistBecomesOne() {
        TestDevice machine = TestDevice.machine("machine", 3, 1);
        settings.adapt(machine);
        assertTrue(settings.chooseNumber(machine, 3));
        assertTrue(settings.chooseNumber(machine, 9));
        check(ITEMS, INPUT, 1, 0);
        // The number is 3, but there is only one output
        settings.chooseNumber(machine, 3);
        assertTrue(settings.chooseMode(machine, OUTPUT));
        check(ITEMS, OUTPUT, 1, 3);
    }

    @Test
    void whatTheDeviceDoesNotHaveChangesNothing() {
        TestDevice machine = TestDevice.machine("machine", 2, 0);
        settings.adapt(machine);
        settings.chooseNumber(machine, 2);
        assertFalse(settings.chooseMode(machine, OUTPUT));
        assertFalse(settings.chooseContent(machine, FLUID));
        check(ITEMS, INPUT, 2, 1);
    }

    /** With Input chosen, but only a tank for Output, the mode follows. */
    @Test
    void newContentTakesTheModeThatExists() {
        TestDevice cokeOven = TestDevice.machine("coke oven", 1, 1)
            .withTanks(false, 1);
        settings.adapt(cokeOven);
        assertTrue(settings.chooseContent(cokeOven, FLUID));
        check(FLUID, OUTPUT, 1, 0);
    }

    // endregion
    // region All

    @Test
    void allForInputOnMachineIsRefused() {
        TestDevice machine = TestDevice.machine("machine", 2, 3);
        settings.adapt(machine);
        assertFalse(settings.chooseAll(machine));
        assertFalse(settings.all());
        settings.chooseMode(machine, OUTPUT);
        assertTrue(settings.chooseAll(machine));
        assertTrue(settings.all());
        assertTrue(settings.worksOn(machine));
    }

    @Test
    void numberTurnsAllOff() {
        TestDevice chest = TestDevice.chest("chest", 27);
        settings.adapt(chest);
        assertTrue(settings.chooseAll(chest));
        assertTrue(settings.all());
        assertTrue(settings.chooseNumber(chest, 5));
        assertFalse(settings.all());
        check(ITEMS, INPUT, 5, 4);
    }

    @Test
    void allEndsWhereItDoesNotWorkAnymore() {
        TestDevice machine = TestDevice.machine("machine", 2, 3);
        settings.adapt(machine);
        settings.chooseMode(machine, OUTPUT);
        settings.chooseAll(machine);
        settings.chooseMode(machine, INPUT);
        assertFalse(settings.all());
        settings.chooseMode(machine, OUTPUT);
        assertFalse(settings.all());
    }

    @Test
    void fluidOnlyPausesAll() {
        TestDevice machine = TestDevice.machine("machine", 1, 2)
            .withTanks(true, 1);
        settings.adapt(machine);
        settings.chooseMode(machine, OUTPUT);
        settings.chooseAll(machine);
        settings.chooseContent(machine, FLUID);
        assertFalse(settings.all());
        assertFalse(settings.chooseAll(machine));
        settings.chooseContent(machine, ITEMS);
        assertTrue(settings.all());
    }

    // endregion
    // region Save

    @Test
    void savedAndLoadedIsTheSame() {
        TestDevice furnace = TestDevice.machine("furnace", 3, 3)
            .withFurnaceAt(-1, 0, 2);
        settings.adapt(furnace);
        settings.chooseMode(furnace, OUTPUT);
        settings.chooseNumber(furnace, 2);
        settings.chooseAll(furnace);

        PlugSettings loaded = new PlugSettings();
        loaded.read(saved(settings));
        assertEquals(saved(settings), saved(loaded));
        assertEquals(ITEMS, loaded.content());
        assertEquals(OUTPUT, loaded.mode());
        assertEquals(4, loaded.index());
        assertTrue(loaded.all());
        assertEquals("furnace", loaded.type());
        assertArrayEquals(new int[] { -1, 0, 2 }, loaded.furnace());
    }

    /** These words are in every world with a plug in it. A renamed one would silently lose its setting. */
    @Test
    void namesInTheSaveStayTheSame() {
        TestDevice furnace = TestDevice.machine("furnace", 3, 3)
            .withFurnaceAt(1, 0, 0)
            .withTanks(false, 2);
        settings.adapt(furnace);
        NBTTagCompound nbt = saved(settings);
        assertEquals(
            new HashSet<>(Arrays.asList("Art", "Richtung", "Nummer", "Slot", "Geraet", "Ofen", "Alle")),
            nbt.func_150296_c());
        assertEquals(0, nbt.getByte("Art"));
        assertEquals(0, nbt.getByte("Richtung"));
        assertEquals("furnace", nbt.getString("Geraet"));

        settings.chooseContent(furnace, FLUID);
        settings.chooseNumber(furnace, 2);
        nbt = saved(settings);
        assertEquals(1, nbt.getByte("Art"));
        assertEquals(1, nbt.getByte("Richtung"));
        assertEquals(2, nbt.getInteger("Nummer"));
        assertEquals(1, nbt.getInteger("Slot"));
    }

    // endregion

    private static NBTTagCompound saved(PlugSettings settings) {
        NBTTagCompound nbt = new NBTTagCompound();
        settings.write(nbt);
        return nbt;
    }

    private void check(Content content, Mode mode, int number, int index) {
        assertEquals(content, settings.content(), "content");
        assertEquals(mode, settings.mode(), "mode");
        assertEquals(index, settings.index(), "index");
        assertEquals(number, saved(settings).getInteger("Nummer"), "number");
    }
}
