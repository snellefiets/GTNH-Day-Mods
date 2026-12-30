package com.snellefiets.daylib.api.window;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

class BodySlotIdTest {

    @Test
    void theListArrivesAsItWasSent() {
        List<BodySlotId> sent = Arrays
            .asList(new BodySlotId("main", 0), new BodySlotId("main", 36), new BodySlotId("baubles", 19));
        ByteBuf buf = Unpooled.buffer();
        BodySlotId.write(buf, sent);
        List<BodySlotId> arrived = BodySlotId.read(buf);
        assertEquals(sent.size(), arrived.size());
        for (int i = 0; i < sent.size(); i++) {
            assertEquals(sent.get(i).place, arrived.get(i).place);
            assertEquals(sent.get(i).slot, arrived.get(i).slot);
        }
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void noSlotsAreAListToo() {
        ByteBuf buf = Unpooled.buffer();
        BodySlotId.write(buf, Collections.emptyList());
        assertEquals(Collections.emptyList(), BodySlotId.read(buf));
    }
}
