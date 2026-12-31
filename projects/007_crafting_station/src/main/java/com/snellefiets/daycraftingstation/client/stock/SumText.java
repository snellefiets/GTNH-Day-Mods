package com.snellefiets.daycraftingstation.client.stock;

import java.util.List;
import java.util.Locale;

import net.minecraft.util.EnumChatFormatting;

/** The line with the sum in the text beside the mouse. */
public final class SumText {

    private static final String SIGN = "\u03a3 ";
    private static final int BELOW_NAME = 1;

    private SumText() {}

    public static String number(long amount) {
        return String.format(Locale.ROOT, "%,d", amount);
    }

    static String line(long sum) {
        return EnumChatFormatting.GRAY + SIGN + EnumChatFormatting.WHITE + number(sum);
    }

    /** Right below the name, unless the line is already there. */
    public static void addTo(List<String> lines, long sum) {
        if (!lines.isEmpty() && !isIn(lines)) lines.add(BELOW_NAME, line(sum));
    }

    public static boolean isIn(List<String> lines) {
        for (String line : lines) {
            String plain = EnumChatFormatting.getTextWithoutFormattingCodes(line);
            if (plain != null && plain.startsWith(SIGN)) return true;
        }
        return false;
    }
}
