package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.snellefiets.daywaterflows.config.SwitchConfig;

/** What is remembered for a world survives saving and loading. */
class WorldFlowStateTest {

    private static final FlowingLiquid WATER = new FlowingLiquid(0, "water", null, null, () -> 5, true);
    private static final FlowingLiquid CREOSOTE = new FlowingLiquid(1, "creosote", null, null, () -> 7, false);

    @TempDir
    Path world;

    /** There is no config file in the test. */
    @BeforeEach
    void switchOn() {
        SwitchConfig.leakyBlocks = true;
    }

    private static WorldFlowState copy(WorldFlowState state) {
        NBTTagCompound nbt = new NBTTagCompound();
        state.writeToNBT(nbt);
        WorldFlowState copy = new WorldFlowState("test");
        copy.readFromNBT(nbt);
        return copy;
    }

    private static WorldFlowSettings settings(boolean paused, boolean reseal, String... off) {
        return new WorldFlowSettings(paused, off, reseal);
    }

    @Test
    void withoutAChoiceNothingChanges() {
        WorldFlowState state = new WorldFlowState("test");
        state.raiseSealNumber();
        WorldFlowState read = copy(state);
        assertNull(read.settings());
        assertEquals(1, read.sealNumber());
        assertEquals(0, read.waitsUntil());
    }

    /** This is what the file of 0.4.0 looks like. */
    @Test
    void oldFileHasNoChoiceYet() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("SealNumber", 3);
        WorldFlowState state = new WorldFlowState("test");
        state.readFromNBT(nbt);
        assertNull(state.settings());
        assertEquals(3, state.sealNumber());
        assertEquals(0, state.waitsUntil());
    }

    @Test
    void settingsSurviveSaving() {
        for (int i = 0; i < 4; i++) {
            boolean paused = i % 2 == 0;
            boolean reseal = i / 2 == 0;
            WorldFlowState state = new WorldFlowState("test");
            state.choose(settings(paused, reseal, "creosote", "oil"));
            assertTrue(state.isDirty());
            WorldFlowSettings read = copy(state).settings();
            assertEquals(paused, read.paused);
            assertEquals(reseal, read.reseal);
            assertArrayEquals(new String[] { "creosote", "oil" }, read.off());
            assertTrue(read.flows(WATER));
            assertFalse(read.flows(CREOSOTE));
        }
    }

    /** The job applies once. Which chunks are still waiting is in the number afterwards. */
    @Test
    void jobBeginsExactlyOnce() {
        WorldFlowState state = new WorldFlowState("test");
        state.raiseSealNumber();
        state.choose(settings(false, true, "creosote"));
        state.raiseAndWait();
        WorldFlowState read = copy(state);
        assertEquals(2, read.sealNumber());
        assertEquals(2, read.waitsUntil());
        assertFalse(read.settings().reseal);
        assertFalse(read.settings().paused);
        assertFalse(
            read.settings()
                .flows(CREOSOTE));
        // An ordinary command afterwards stops nothing
        read.raiseSealNumber();
        assertEquals(3, read.sealNumber());
        assertEquals(2, read.waitsUntil());
    }

    /** A world from before water could seep: only the screen may allow it, not just any switch. */
    @Test
    void oldWorldIsAskedAboutSeeping() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setBoolean("Chosen", true);
        WorldFlowState old = new WorldFlowState("test");
        old.readFromNBT(nbt);
        assertTrue(old.isNewToSeeping());
        old.choose(settings(false, false));
        assertTrue(copy(old).isNewToSeeping());
        old.answer(settings(false, false));
        assertFalse(old.isNewToSeeping());
        assertFalse(copy(old).isNewToSeeping());
    }

    /** Whoever decides in a new world has nothing to be told about. */
    @Test
    void newWorldIsNotAskedTwice() {
        WorldFlowState state = new WorldFlowState("test");
        assertFalse(state.isNewToSeeping());
        state.choose(settings(false, false));
        assertFalse(copy(state).isNewToSeeping());
    }

    /** With the switch off there is nothing to ask. */
    @Test
    void withoutSeepingNobodyIsAsked() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setBoolean("Chosen", true);
        WorldFlowState old = new WorldFlowState("test");
        old.readFromNBT(nbt);
        SwitchConfig.leakyBlocks = false;
        assertFalse(old.isNewToSeeping());
    }

    /** Before loading, the mod writes by itself. The file has to look like Minecraft's. */
    @Test
    void fileLooksLikeMinecraftWroteIt() throws IOException {
        WorldFlowState state = WorldFlowFile.read(world.toFile());
        assertNull(state.settings());
        state.raiseSealNumber();
        state.choose(settings(true, true, "water"));
        WorldFlowFile.write(world.toFile(), state);

        Path file = world.resolve("data/daywaterflows.dat");
        NBTTagCompound outer = CompressedStreamTools.readCompressed(Files.newInputStream(file));
        NBTTagCompound inner = outer.getCompoundTag("data");
        assertEquals(1, inner.getInteger("SealNumber"));
        assertTrue(inner.getBoolean("Chosen"));
        assertTrue(inner.getBoolean("Paused"));
        assertTrue(inner.getBoolean("Reseal"));

        WorldFlowState read = WorldFlowFile.read(world.toFile());
        assertEquals(1, read.sealNumber());
        assertFalse(
            read.settings()
                .flows(WATER));
        read.choose(
            read.settings()
                .withResealing(false));
        WorldFlowFile.write(world.toFile(), read);
        assertFalse(
            WorldFlowFile.read(world.toFile())
                .settings().reseal);
        try (java.util.stream.Stream<Path> all = Files.list(file.getParent())) {
            assertEquals(1, all.count());
        }
    }
}
