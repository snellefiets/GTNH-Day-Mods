package com.snellefiets.dayhopperplus.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayhopperplus.DayHopperPlusConfig;
import com.snellefiets.dayhopperplus.GameStandIn;
import com.snellefiets.dayhopperplus.hopper.TileHopperPlus;

class HopperContainerTest {

    private static final EntityPlayer NOBODY = null;

    private final InventoryPlayer inventory = new InventoryPlayer(NOBODY);
    private final TileHopperPlus hopper = new TileHopperPlus();
    private int slotsBefore;

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    @BeforeEach
    void useTwoSlots() {
        slotsBefore = DayHopperPlusConfig.slots;
        DayHopperPlusConfig.slots = 2;
    }

    @AfterEach
    void resetSlots() {
        DayHopperPlusConfig.slots = slotsBefore;
    }

    @Test
    void slotsAreCentered() {
        int windowWidth = 176;
        int iconSize = 16;
        for (int slots = 1; slots <= 5; slots++) {
            HopperContainer container = new HopperContainer(inventory, hopper, slots);
            assertEquals(slots + 36, container.inventorySlots.size());
            Slot first = container.getSlot(0);
            Slot last = container.getSlot(slots - 1);
            assertEquals(windowWidth - iconSize, first.xDisplayPosition + last.xDisplayPosition);
            assertEquals(container.left(), first.xDisplayPosition);
        }
    }

    /** The window draws the picture of the normal hopper. */
    @Test
    void fiveSlotsAreWhereTheNormalHopperHasThem() {
        assertEquals(44, new HopperContainer(inventory, hopper, 5).left());
    }

    @Test
    void shiftClickMovesOutOfTheHopper() {
        hopper.setInventorySlotContents(1, new ItemStack(Items.coal, 5));
        ItemStack moved = new HopperContainer(inventory, hopper, 2).transferStackInSlot(NOBODY, 1);
        assertEquals(5, moved.stackSize);
        assertNull(hopper.getStackInSlot(1));
        assertEquals(5, inInventory());
    }

    @Test
    void shiftClickMovesIntoTheHopper() {
        hopper.setInventorySlotContents(0, new ItemStack(Items.coal, 60));
        hopper.setInventorySlotContents(1, new ItemStack(Items.stick, 1));
        inventory.setInventorySlotContents(9, new ItemStack(Items.coal, 10));
        new HopperContainer(inventory, hopper, 2).transferStackInSlot(NOBODY, 2);
        assertEquals(64, hopper.getStackInSlot(0).stackSize);
        assertEquals(6, inInventory());
    }

    @Test
    void shiftClickWithoutRoomMovesNothing() {
        hopper.setInventorySlotContents(0, new ItemStack(Items.stick, 1));
        hopper.setInventorySlotContents(1, new ItemStack(Items.stick, 1));
        inventory.setInventorySlotContents(9, new ItemStack(Items.coal, 10));
        assertNull(new HopperContainer(inventory, hopper, 2).transferStackInSlot(NOBODY, 2));
        assertEquals(10, inInventory());
    }

    private int inInventory() {
        int count = 0;
        for (ItemStack stack : inventory.mainInventory) {
            if (stack != null) count += stack.stackSize;
        }
        return count;
    }
}
