package com.snellefiets.daydiningtable.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daydiningtable.GameStandIn;
import com.snellefiets.daydiningtable.food.MealState;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

class MealStatusTest {

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    @Test
    void everyFieldArrives() {
        ItemStack named = new ItemStack(Items.apple, 7, 1);
        named.setTagCompound(new NBTTagCompound());
        named.getTagCompound()
            .setString("Cook", "Snellefiets");
        MealStatus sent = new MealStatus();
        sent.windowId = 42;
        sent.state = MealState.EATING;
        sent.bite = new ItemStack(Items.bread);
        sent.duration = 64;
        sent.eaten = Arrays.asList(named, new ItemStack(Items.cookie, 3));
        sent.ineffective = Arrays.asList(new ItemStack(Items.carrot));

        MealStatus arrived = received(sent);
        assertEquals(42, arrived.windowId);
        assertEquals(MealState.EATING, arrived.state);
        assertTrue(ItemStack.areItemStacksEqual(sent.bite, arrived.bite));
        assertEquals(64, arrived.duration);
        assertSameStacks(sent.eaten, arrived.eaten);
        assertSameStacks(sent.ineffective, arrived.ineffective);
    }

    @Test
    void everyStateArrivesWithoutABite() {
        for (MealState state : MealState.values()) {
            MealStatus sent = new MealStatus();
            sent.state = state;
            MealStatus arrived = received(sent);
            assertEquals(state, arrived.state);
            assertNull(arrived.bite);
            assertTrue(arrived.eaten.isEmpty());
            assertTrue(arrived.ineffective.isEmpty());
        }
    }

    private static MealStatus received(MealStatus sent) {
        ByteBuf buffer = Unpooled.buffer();
        sent.toBytes(buffer);
        MealStatus arrived = new MealStatus();
        arrived.fromBytes(buffer);
        assertFalse(buffer.isReadable(), "Something was sent that nobody reads");
        return arrived;
    }

    private static void assertSameStacks(List<ItemStack> expected, List<ItemStack> actual) {
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertTrue(ItemStack.areItemStacksEqual(expected.get(i), actual.get(i)), "Entry " + i);
        }
    }
}
