package com.snellefiets.daytoolstation.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.snellefiets.daytoolstation.repair.RepairMode;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

class ChoiceMessageTest {

    private static ChoiceMessage received(ByteBuf data) {
        ChoiceMessage message = new ChoiceMessage();
        message.fromBytes(data);
        return message;
    }

    @Test
    void everyChoiceArrivesAsItWasSent() {
        for (RepairMode choice : RepairMode.values()) {
            ByteBuf data = Unpooled.buffer();
            new ChoiceMessage(choice).toBytes(data);
            assertEquals(choice, received(data).choice());
            assertEquals(0, data.readableBytes());
        }
    }

    @Test
    void aNumberThatDoesNotExistIsNoChoice() {
        for (int number : new int[] { -1, RepairMode.values().length, Byte.MAX_VALUE }) {
            assertNull(
                received(
                    Unpooled.buffer()
                        .writeByte(number)).choice());
        }
    }
}
