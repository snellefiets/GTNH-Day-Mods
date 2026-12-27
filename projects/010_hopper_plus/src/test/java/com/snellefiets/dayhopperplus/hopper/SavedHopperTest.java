package com.snellefiets.dayhopperplus.hopper;

import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayhopperplus.DayHopperPlusConfig;
import com.snellefiets.dayhopperplus.GameStandIn;

class SavedHopperTest {

    /** Worlds contain this name, so it is spelled out here instead of using the constant. */
    private static final String INPUT_KEY = "Eingang";
    private static final String SIGNAL_KEY = "Powered";

    private int slotsBefore;

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
        TileEntity.addMapping(TileHopperPlus.class, "dayhopperplus:hopper_plus");
    }

    @BeforeEach
    void rememberSlots() {
        slotsBefore = DayHopperPlusConfig.slots;
    }

    @AfterEach
    void resetSlots() {
        DayHopperPlusConfig.slots = slotsBefore;
    }

    @Test
    void everythingComesBack() {
        DayHopperPlusConfig.slots = 5;
        NBTTagCompound nbt = saved(new TileHopperPlus());
        nbt.setByte(INPUT_KEY, (byte) NORTH.ordinal());
        TileHopperPlus first = loaded(nbt, UP);
        first.func_145886_a("Coal");
        first.func_145896_c(7);
        for (int slot = 0; slot < 5; slot++) {
            first.setInventorySlotContents(slot, new ItemStack(Items.coal, slot + 1));
        }

        TileHopperPlus second = loaded(saved(first), UP);
        assertEquals(NORTH, second.input());
        assertEquals("Coal", second.getInventoryName());
        assertEquals(7, saved(second).getInteger("TransferCooldown"));
        for (int slot = 0; slot < 5; slot++) {
            assertEquals(slot + 1, second.getStackInSlot(slot).stackSize);
            assertEquals(
                Items.coal,
                second.getStackInSlot(slot)
                    .getItem());
        }
        assertEquals(saved(first), saved(second));
    }

    @Test
    void loweringTheNumberOfSlotsLosesNothing() {
        DayHopperPlusConfig.slots = 5;
        TileHopperPlus hopper = new TileHopperPlus();
        hopper.setInventorySlotContents(4, new ItemStack(Items.coal, 9));
        NBTTagCompound nbt = saved(hopper);

        DayHopperPlusConfig.slots = 1;
        TileHopperPlus loaded = loaded(nbt, DOWN);
        assertEquals(1, loaded.getSizeInventory());
        assertEquals(9, loaded.getStackInSlot(4).stackSize);
        assertEquals(nbt, saved(loaded));
    }

    @Test
    void neverTurnedMeansOppositeTheOutput() {
        TileHopperPlus hopper = loaded(saved(new TileHopperPlus()), EAST);
        assertEquals(EAST.getOpposite(), hopper.input());
        assertFalse(saved(hopper).hasKey(INPUT_KEY));
    }

    @Test
    void invalidInputCountsAsNeverTurned() {
        for (byte invalid : new byte[] { -1, 6, 99, (byte) EAST.ordinal() }) {
            NBTTagCompound nbt = saved(new TileHopperPlus());
            nbt.setByte(INPUT_KEY, invalid);
            assertEquals(EAST.getOpposite(), loaded(nbt, EAST).input());
        }
    }

    /** Otherwise it would have to look into the chunk next door after loading. */
    @Test
    void signalIsKept() {
        for (boolean isPowered : new boolean[] { true, false }) {
            NBTTagCompound nbt = saved(new TileHopperPlus());
            nbt.setBoolean(SIGNAL_KEY, isPowered);
            NBTTagCompound again = saved(loaded(nbt, UP));
            assertTrue(again.hasKey(SIGNAL_KEY));
            assertEquals(isPowered, again.getBoolean(SIGNAL_KEY));
        }
    }

    /** Worlds before 0.2.4 do not know the signal, there it is checked once. */
    @Test
    void unknownSignalStaysUnknown() {
        assertFalse(saved(loaded(saved(new TileHopperPlus()), UP)).hasKey(SIGNAL_KEY));
    }

    @Test
    void inputIsSavedUnderItsOldName() {
        NBTTagCompound nbt = saved(new TileHopperPlus());
        nbt.setByte(INPUT_KEY, (byte) NORTH.ordinal());
        NBTTagCompound again = saved(loaded(nbt, UP));
        assertTrue(again.hasKey(INPUT_KEY));
        assertEquals(NORTH.ordinal(), again.getByte(INPUT_KEY));
    }

    private static NBTTagCompound saved(TileHopperPlus hopper) {
        NBTTagCompound nbt = new NBTTagCompound();
        hopper.writeToNBT(nbt);
        return nbt;
    }

    /** @param output is in the metadata of the block, which is normally asked from the world */
    private static TileHopperPlus loaded(NBTTagCompound nbt, ForgeDirection output) {
        TileHopperPlus hopper = new TileHopperPlus();
        hopper.readFromNBT(nbt);
        hopper.blockMetadata = output.ordinal();
        return hopper;
    }
}
