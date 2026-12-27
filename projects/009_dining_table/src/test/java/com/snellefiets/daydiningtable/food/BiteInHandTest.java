package com.snellefiets.daydiningtable.food;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daydiningtable.GameStandIn;

class BiteInHandTest {

    private static final int SELECTED = 4;

    private final InventoryPlayer inventory = new InventoryPlayer(null);
    private final ItemStack bite = new ItemStack(Items.apple);
    private final ItemStack sword = new ItemStack(Items.iron_sword);
    private final ItemStack bowl = new ItemStack(Items.bowl);

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    @Test
    void theBiteIsInTheHandAndTheHeldItemReturns() {
        BiteInHand hand = holding(sword);
        assertSame(bite, inventory.getCurrentItem());
        hand.putBack();
        assertSame(sword, inventory.getCurrentItem());
    }

    @Test
    void anEmptyHandIsEmptyAgain() {
        BiteInHand hand = holding(null);
        assertSame(bite, inventory.getCurrentItem());
        hand.putBack();
        assertNull(inventory.getCurrentItem());
    }

    @Test
    void theHeldItemReturnsToItsSlotEvenIfAnotherOneIsSelectedNow() {
        BiteInHand hand = holding(sword);
        inventory.currentItem = 0;
        hand.putBack();
        assertSame(sword, inventory.getStackInSlot(SELECTED));
        assertNull(inventory.getStackInSlot(0));
    }

    @Test
    void whatTheFoodReturnsIsLeft() {
        BiteInHand hand = holding(sword);
        assertSame(bowl, hand.leftover(bowl));
        assertNull(hand.leftover(null));
        bite.stackSize = 0;
        assertSame(bite, hand.leftover(bite));
    }

    @Test
    void foodThatEmptiesTheHandItselfIsUsedUp() {
        BiteInHand hand = holding(sword);
        inventory.setInventorySlotContents(SELECTED, null);
        assertNull(hand.leftover(bite));
    }

    @Test
    void foodThatPutsSomethingIntoTheHandLeavesThat() {
        BiteInHand hand = holding(sword);
        inventory.setInventorySlotContents(SELECTED, bowl);
        assertSame(bowl, hand.leftover(bite));
    }

    private BiteInHand holding(ItemStack held) {
        inventory.currentItem = SELECTED;
        inventory.setInventorySlotContents(SELECTED, held);
        return new BiteInHand(inventory, bite);
    }
}
