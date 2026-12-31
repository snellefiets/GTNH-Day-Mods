package com.snellefiets.daycraftingstation.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.station.Game;
import com.snellefiets.daycraftingstation.storage.Pile;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

class BulkContentsTest {

    @BeforeAll
    static void startGame() {
        Game.start();
    }

    @Test
    void arrivesAsItWasSent() {
        ItemStack tagged = new ItemStack(Items.dye, 1, 4);
        tagged.setTagCompound(new NBTTagCompound());
        tagged.getTagCompound()
            .setInteger("test", 7);
        BulkContents sent = new BulkContents(
            Arrays.asList(new Pile(tagged, 5_000_000_000L), new Pile(new ItemStack(Items.apple), 1)));
        ByteBuf buffer = Unpooled.buffer();
        sent.toBytes(buffer);
        BulkContents received = new BulkContents();
        received.fromBytes(buffer);
        assertEquals(0, buffer.readableBytes());
        assertEquals(2, received.piles.size());
        for (int i = 0; i < 2; i++) {
            Pile before = sent.piles.get(i);
            Pile after = received.piles.get(i);
            assertEquals(before.amount, after.amount);
            assertTrue(ItemStack.areItemStacksEqual(before.item, after.item));
        }
    }
}
