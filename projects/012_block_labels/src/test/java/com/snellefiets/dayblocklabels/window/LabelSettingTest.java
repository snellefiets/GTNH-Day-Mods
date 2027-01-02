package com.snellefiets.dayblocklabels.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class LabelSettingTest {

    private static void assertSets(LabelSetting setting, int value, int button) {
        assertEquals(button, setting.button(value));
        assertEquals(setting, LabelSetting.of(button));
        assertEquals(value, setting.value(button));
    }

    /** Client and server have to agree on them. */
    @Test
    void everyButtonKeepsItsNumber() {
        assertSets(LabelSetting.POSITION, 0, 0);
        assertSets(LabelSetting.POSITION, 8, 8);
        assertSets(LabelSetting.SIZE, 0, 10);
        assertSets(LabelSetting.SIZE, 2, 12);
        assertSets(LabelSetting.ROTATION, 0, 20);
        assertSets(LabelSetting.WOOD, 0, 30);
        assertSets(LabelSetting.WOOD, 5, 35);
    }

    @Test
    void numbersWithoutAButtonSetNothing() {
        for (int wrong : new int[] { -1, 9, 13, 19, 21, 29, 36, 1000 }) assertNull(LabelSetting.of(wrong), "" + wrong);
    }
}
