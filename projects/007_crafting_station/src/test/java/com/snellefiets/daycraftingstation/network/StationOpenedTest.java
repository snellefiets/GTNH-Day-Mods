package com.snellefiets.daycraftingstation.network;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.Offset;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/** What the server writes is what the client reads. */
class StationOpenedTest {

    private static StationOpened sent(StationOpened message) {
        ByteBuf buffer = Unpooled.buffer();
        message.toBytes(buffer);
        StationOpened arrived = new StationOpened();
        arrived.fromBytes(buffer);
        assertEquals(0, buffer.readableBytes());
        return arrived;
    }

    @Test
    void everyFieldArrives() {
        CombinedStorage.Part doubleChest = new CombinedStorage.Part(
            false,
            64,
            new Offset[] { new Offset(-1, 0, 1), new Offset(-2, 0, 1) },
            "Erze & Öl");
        CombinedStorage.Part barrel = new CombinedStorage.Part(true, 300, new Offset[] { new Offset(1, -1, 0) }, "");
        CombinedStorage.Layout layout = new CombinedStorage.Layout(
            new CombinedStorage.Part[] { doubleChest, barrel },
            new int[] { 1, 0, 0 },
            new int[] { 0, 53, 1400 },
            2,
            CombinedStorage.NONE,
            1);
        StationOpened arrived = sent(new StationOpened(-30_000_000, 255, 29_999_999, true, false, layout));

        assertEquals(-30_000_000, arrived.x);
        assertEquals(255, arrived.y);
        assertEquals(29_999_999, arrived.z);
        assertTrue(arrived.toolStation);
        assertFalse(arrived.clickIntoGrid);
        assertEquals(2, arrived.layout.parts.length);
        assertSame(doubleChest, arrived.layout.parts[0]);
        assertSame(barrel, arrived.layout.parts[1]);
        assertArrayEquals(layout.storageOf, arrived.layout.storageOf);
        assertArrayEquals(layout.slotInStorage, arrived.layout.slotInStorage);
        assertEquals(2, arrived.layout.occupied);
        assertEquals(CombinedStorage.NONE, arrived.layout.openTab);
        assertEquals(1, arrived.layout.mainChest);
    }

    private static void assertSame(CombinedStorage.Part expected, CombinedStorage.Part actual) {
        assertEquals(expected.bulk, actual.bulk);
        assertEquals(expected.stackLimit, actual.stackLimit);
        assertArrayEquals(expected.positions, actual.positions);
        assertEquals(expected.name, actual.name);
    }

    @Test
    void aStationWithoutChestsHasNoLayout() {
        StationOpened arrived = sent(new StationOpened(1, 2, 3, false, true, null));
        assertNull(arrived.layout);
        assertFalse(arrived.toolStation);
        assertTrue(arrived.clickIntoGrid);
    }
}
