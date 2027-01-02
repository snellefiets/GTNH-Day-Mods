package com.snellefiets.dayblocklabels.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayblocklabels.GameStandIn;
import com.snellefiets.dayblocklabels.label.InscriptionChange;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/** What the client sends is what the server reads. */
class MessagesTest {

    private static final int WINDOW = 1234;
    private static final short UNKNOWN_ITEM = 31_999;

    @BeforeAll
    static void startItems() {
        GameStandIn.start();
    }

    private static <T extends IMessage> T sent(IMessage message, T received) {
        ByteBuf buffer = Unpooled.buffer();
        message.toBytes(buffer);
        received.fromBytes(buffer);
        assertEquals(0, buffer.readableBytes());
        return received;
    }

    @Test
    void clickArrivesAtTheSamePlace() {
        CtrlClickMessage click = sent(new CtrlClickMessage(-30_000_000, 255, 29_999_999, 5), new CtrlClickMessage());
        assertEquals(-30_000_000, click.x);
        assertEquals(255, click.y);
        assertEquals(29_999_999, click.z);
        assertEquals(5, click.side);
    }

    @Test
    void everyChangeOfAnInscriptionArrives() {
        for (InscriptionChange change : InscriptionChange.values()) {
            InscriptionMessage message = sent(
                new InscriptionMessage(WINDOW, change, "Ore \u00FC"),
                new InscriptionMessage());
            assertEquals(WINDOW, message.windowId);
            assertEquals(change, message.change);
            assertEquals("Ore \u00FC", message.text);
        }
    }

    @Test
    void changeThatDoesNotExistIsNone() {
        ByteBuf buffer = Unpooled.buffer();
        new InscriptionMessage(WINDOW, InscriptionChange.CLEAR, "").toBytes(buffer);
        buffer.setByte(Integer.BYTES, 200);
        InscriptionMessage message = new InscriptionMessage();
        message.fromBytes(buffer);
        assertNull(message.change);
    }

    @Test
    void chosenItemArrivesWithItsExtraData() {
        ItemStack named = new ItemStack(Items.coal, 1, 1);
        named.setStackDisplayName("Charcoal");
        ItemChoiceMessage choice = sent(new ItemChoiceMessage(WINDOW, 2, named), new ItemChoiceMessage());
        assertEquals(WINDOW, choice.windowId);
        assertEquals(2, choice.slot);
        assertTrue(ItemStack.areItemStacksEqual(named, choice.item));
    }

    @Test
    void removingAnItemArrives() {
        assertNull(sent(new ItemChoiceMessage(WINDOW, 0, null), new ItemChoiceMessage()).item);
    }

    /** The window refuses such a stack. */
    @Test
    void unknownItemArrivesAsStackWithoutItem() {
        ByteBuf buffer = Unpooled.buffer();
        new ItemChoiceMessage(WINDOW, 0, new ItemStack(Items.apple)).toBytes(buffer);
        buffer.setShort(Integer.BYTES + Byte.BYTES, UNKNOWN_ITEM);
        ItemChoiceMessage choice = new ItemChoiceMessage();
        choice.fromBytes(buffer);
        assertNull(choice.item.getItem());
    }
}
