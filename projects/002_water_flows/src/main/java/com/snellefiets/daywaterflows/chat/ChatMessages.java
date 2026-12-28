package com.snellefiets.daywaterflows.chat;

import java.util.function.Consumer;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.sealing.LeakRules;
import com.snellefiets.daywaterflows.sealing.LeakSealer;
import com.snellefiets.daywaterflows.sealing.SealingResult;

/** What the mod writes into the chat. It is only translated at the player. */
public final class ChatMessages {

    private ChatMessages() {}

    public static IChatComponent text(String name, Object... values) {
        return new ChatComponentTranslation(key(name), values);
    }

    public static String key(String name) {
        return DayWaterFlows.MOD_ID + ".command." + name;
    }

    /** What came out of the sealing, one line after the other. */
    public static void report(Consumer<IChatComponent> target, SealingResult result) {
        target.accept(
            result.isSecondLook ? text("second_look_done", result.blocks)
                : text("sealed", result.chunks, result.blocks));
        if (result.blocks > 0) {
            target.accept(text("second_look", LeakSealer.SECOND_LOOK_SECONDS));
        }
        if (result.missing > 0) {
            target.accept(text("skipped", result.missing));
        }
        if (result.tooWide > 0) {
            target.accept(text("too_wide", result.tooWide, LeakRules.MAX, result.x, result.y, result.z));
        }
    }
}
