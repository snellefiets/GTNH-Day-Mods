package com.snellefiets.daylib.fuel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.DayLibItems;

/** The burn time, and what the tooltip promises about it. */
class CreosoteCoalTest {

    private static final int FURNACE_TICKS_PER_ITEM = 200;
    private static final int COAL_TICKS = 1600;

    private static void assertTooltipSays(String promise) throws IOException {
        try (InputStream in = CreosoteCoalTest.class.getResourceAsStream("/assets/daylib/lang/en_US.lang")) {
            assertTrue(
                IOUtils.toString(in, StandardCharsets.UTF_8)
                    .contains(promise),
                "The tooltip should say: " + promise);
        }
    }

    @Test
    void tooltipNamesTheItemsOnePieceSmelts() throws IOException {
        assertTooltipSays("One piece smelts " + CreosoteCoal.BURN_TICKS / FURNACE_TICKS_PER_ITEM + " items");
    }

    @Test
    void onePieceSmeltsWholeItems() {
        assertEquals(0, CreosoteCoal.BURN_TICKS % FURNACE_TICKS_PER_ITEM);
    }

    @Test
    void tooltipComparesWithCoal() throws IOException {
        String times = BigDecimal.valueOf(CreosoteCoal.BURN_TICKS)
            .divide(BigDecimal.valueOf(COAL_TICKS))
            .stripTrailingZeros()
            .toPlainString();
        assertTooltipSays("but " + times + " times as long");
    }

    @Test
    void onlyTheCoalBurns() {
        DayLibItems.creosoteCoal = new Item();
        CreosoteCoal fuel = new CreosoteCoal();
        assertEquals(CreosoteCoal.BURN_TICKS, fuel.getBurnTime(new ItemStack(DayLibItems.creosoteCoal)));
        assertEquals(0, fuel.getBurnTime(new ItemStack(new Item())));
    }
}
