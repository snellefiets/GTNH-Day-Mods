package com.snellefiets.daylib.glass.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.Inspection;

class PageTest {

    /** Every letter is 5 pixels wide, and lines break anywhere. */
    private static final class TestLetters implements Page.Letters {

        @Override
        public String name(ItemStack subject) {
            return "Wheat";
        }

        @Override
        public String read(IChatComponent line) {
            return line.getUnformattedText();
        }

        @Override
        public int width(String text) {
            return 5 * text.length();
        }

        @Override
        public List<String> wrap(String text, int width) {
            List<String> lines = new ArrayList<>();
            int most = width / 5;
            for (int i = 0; i < text.length(); i += most) {
                lines.add(text.substring(i, Math.min(text.length(), i + most)));
            }
            return lines;
        }
    }

    private static Inspection inspection() {
        Inspection inspection = new Inspection(null).brief(new ChatComponentText("Watered"))
            .brief(new ChatComponentText("Drinks in 2 Tickbreaks"));
        inspection.section(new ChatComponentText("Now"))
            .line(new ChatComponentText("first"))
            .line(new ChatComponentText("second"));
        inspection.section(new ChatComponentText("Empty"));
        inspection.section(new ChatComponentText("Growth"))
            .line(new ChatComponentText("57 %"));
        return inspection;
    }

    private static String places(Page page) {
        StringBuilder places = new StringBuilder();
        for (Page.Text text : page.texts) {
            places.append(text.text)
                .append('@')
                .append(text.x)
                .append(',')
                .append(text.y)
                .append(' ');
        }
        return places.toString()
            .trim();
    }

    @Test
    void theBoxIsAsWideAsItsLongestLine() {
        Page page = Page.brief(Collections.singletonList(inspection()), new TestLetters(), 300);
        assertEquals("Wheat@20,0 Watered@20,10 Drinks in 2 Tickbreaks@20,20", places(page));
        assertEquals(20 + 22 * 5, page.width());
        assertEquals(30, page.height());
    }

    @Test
    void theBoxNeverGetsSmallerThanThePicture() {
        Page page = Page.brief(Collections.singletonList(new Inspection(null)), new TestLetters(), 300);
        assertEquals(Page.ICON, page.height());
    }

    @Test
    void longLinesAreWrapped() {
        Page page = Page.brief(Collections.singletonList(inspection()), new TestLetters(), 20 + 50);
        assertTrue(page.width() <= 70);
        assertEquals("Wheat@20,0 Watered@20,10 Drinks in @20,20 2 Tickbrea@20,30 ks@20,40", places(page));
    }

    @Test
    void theLinesOfTheReportStartBesideTheTitles() {
        Page page = Page.report(Collections.singletonList(inspection()), new TestLetters(), 300);
        assertEquals("Wheat@20,4 Now@0,22 first@38,22 second@38,32 Growth@0,48 57 %@38,48", places(page));
        assertEquals(58, page.height());
    }

    @Test
    void severalModsStandBelowEachOther() {
        List<Inspection> two = Arrays.asList(inspection(), inspection());
        Page box = Page.brief(two, new TestLetters(), 300);
        assertEquals(40, box.pictures.get(1).y);
        assertEquals(70, box.height());
        Page report = Page.report(two, new TestLetters(), 300);
        assertEquals(68, report.pictures.get(1).y);
        assertEquals(126, report.height());
    }

    @Test
    void scrollingStopsAtBothEnds() {
        Scroll scroll = new Scroll();
        scroll.fit(100, 120);
        scroll.move(50);
        assertEquals(0, scroll.offset());
        scroll.fit(300, 120);
        assertTrue(scroll.isNeeded());
        scroll.move(50);
        assertEquals(50, scroll.offset());
        scroll.move(500);
        assertEquals(180, scroll.offset());
        assertEquals(120, scroll.barEnd());
        scroll.fit(200, 120);
        assertEquals(80, scroll.offset());
        scroll.move(-500);
        assertEquals(0, scroll.offset());
        assertEquals(0, scroll.barStart());
    }
}
