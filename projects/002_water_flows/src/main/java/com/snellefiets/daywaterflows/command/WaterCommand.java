package com.snellefiets.daywaterflows.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daywaterflows.chat.ChatMessages;
import com.snellefiets.daywaterflows.config.MessengerConfig;
import com.snellefiets.daywaterflows.flow.FlowSwitches;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.flow.TickClock;
import com.snellefiets.daywaterflows.messenger.Messengers;
import com.snellefiets.daywaterflows.overworld.Overworld;
import com.snellefiets.daywaterflows.sealing.LeakSealer;
import com.snellefiets.daywaterflows.sealing.SealingListener;

/**
 * /water [radius] counts to check that really nothing gets lost. /water on and /water off flip the main switch, with a
 * name behind it only the switch of this liquid. /water seal closes leaks a lake is running out of right now, with all
 * behind it in the whole world. Only for admins.
 */
public final class WaterCommand extends CommandBase {

    private static final String ON = "on";
    private static final String OFF = "off";
    private static final String SEAL = "seal";
    private static final String ALL = "all";
    private static final int RADIUS = 3;
    private static final int MAX_RADIUS = 8;
    static final int WHOLE_WORLD = -1;
    private static final int ADMIN = 2;

    @Override
    public String getCommandName() {
        return "water";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return ChatMessages.key("usage");
    }

    @Override
    public int getRequiredPermissionLevel() {
        return ADMIN;
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, ON, OFF, SEAL);
        }
        if (args.length == 2 && args[0].equals(SEAL)) {
            return getListOfStringsMatchingLastWord(args, ALL);
        }
        return args.length == 2 && isSwitch(args[0]) ? getListOfStringsFromIterableMatchingLastWord(args, names())
            : null;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0) {
            count(sender, RADIUS);
        } else if (args[0].equals(SEAL)) {
            seal(sender, sealingRadius(sender, args));
        } else if (!isSwitch(args[0])) {
            count(sender, parseIntBounded(sender, args[0], 0, MAX_RADIUS));
        } else if (args.length == 1) {
            setMainSwitch(sender, args[0].equals(ON));
        } else {
            set(sender, args[1], args[0].equals(ON));
        }
    }

    private static boolean isSwitch(String word) {
        return word.equals(ON) || word.equals(OFF);
    }

    // Switches --------------------------------------------------------------------------------

    /** Works in every dimension and from the console. */
    private static void setMainSwitch(ICommandSender sender, boolean on) {
        FlowSwitches.setMainSwitch(!on);
        sender.addChatMessage(ChatMessages.text(on ? "running" : "paused"));
        if (on) {
            for (FlowingLiquid liquid : FlowingLiquids.all()) {
                sender.addChatMessage(state(liquid));
            }
        }
    }

    private static void set(ICommandSender sender, String name, boolean on) {
        FlowingLiquid liquid = FlowingLiquids.of(name.toLowerCase(Locale.ROOT));
        if (liquid == null) {
            throw new CommandException(ChatMessages.key("unknown"), String.join(", ", names()));
        }
        FlowSwitches.set(liquid, on);
        sender.addChatMessage(state(liquid));
        sayIfPaused(sender);
    }

    private static List<String> names() {
        List<String> names = new ArrayList<>();
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            names.add(liquid.name);
        }
        return names;
    }

    /** How its own switch is set, exactly as in the menu. */
    private static IChatComponent state(FlowingLiquid liquid) {
        return ChatMessages.text(FlowSwitches.isSwitchedOn(liquid) ? "flows" : "stands_still", name(liquid));
    }

    private static void sayIfPaused(ICommandSender sender) {
        if (FlowSwitches.isPaused()) {
            sender.addChatMessage(ChatMessages.text("paused"));
        }
    }

    // Sealing ---------------------------------------------------------------------------------

    /** What stands behind "seal". */
    static int sealingRadius(ICommandSender sender, String... args) {
        if (args.length == 1) {
            return RADIUS;
        }
        return args[1].equals(ALL) ? WHOLE_WORLD : parseIntBounded(sender, args[1], 0, MAX_RADIUS);
    }

    private static void seal(ICommandSender sender, int radius) {
        Overworld overworld = Overworld.of(sender.getEntityWorld());
        if (overworld == null) {
            sender.addChatMessage(ChatMessages.text("elsewhere"));
            return;
        }
        LeakSealer leakSealer = overworld.sealing.leaks;
        if (!leakSealer.canSeal()) {
            sender.addChatMessage(ChatMessages.text("nothing_to_seal"));
            sayIfPaused(sender);
            return;
        }
        ChunkCoordinates pos = sender.getPlayerCoordinates();
        SealingListener answer = new SenderListener(sender);
        sender.addChatMessage(
            radius == WHOLE_WORLD ? ChatMessages.text("sealing_all", leakSealer.sealAll(answer))
                : ChatMessages.text("sealing", leakSealer.seal(pos.posX >> 4, pos.posZ >> 4, radius, answer)));
    }

    // Counting --------------------------------------------------------------------------------

    private static void count(ICommandSender sender, int radius) {
        LiquidFlow flow = LiquidFlow.of(sender.getEntityWorld());
        if (flow == null) {
            sender.addChatMessage(ChatMessages.text("elsewhere"));
            return;
        }
        ChunkCoordinates pos = sender.getPlayerCoordinates();
        int chunkX = pos.posX >> 4;
        int chunkZ = pos.posZ >> 4;
        sayIfPaused(sender);
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            long steps = flow.counts.steps(liquid, chunkX, chunkZ, radius);
            sender.addChatMessage(state(liquid));
            sender.addChatMessage(ChatMessages.text("amount", name(liquid), radius, steps, blocks(steps)));
            sender.addChatMessage(
                ChatMessages.text("leftovers", flow.counts.leftoverSteps(liquid, chunkX, chunkZ, radius)));
        }
        long all = flow.counts.active();
        long near = flow.counts.activeNear();
        sender.addChatMessage(ChatMessages.text("active", flow.counts.activeAround(chunkX, chunkZ, radius), all));
        sender.addChatMessage(ChatMessages.text("near_far", near, all - near));
        sender.addChatMessage(ChatMessages.text("not_ready", flow.counts.notReady()));
        sender.addChatMessage(longDistance(Overworld.of(flow.world).messengers));
        TickClock clock = flow.clock;
        sender.addChatMessage(
            ChatMessages.text("time", duration(clock.last()), duration(clock.average()), duration(clock.highest())));
    }

    private static IChatComponent longDistance(Messengers messengers) {
        return MessengerConfig.enabled ? ChatMessages.text("long_distance", messengers.sent(), messengers.found())
            : ChatMessages.text("long_distance_off");
    }

    /** 13 steps are "1 5/8". */
    static String blocks(long steps) {
        long whole = steps / IRuleWorld.FULL;
        long leftover = steps % IRuleWorld.FULL;
        return leftover == 0 ? Long.toString(whole) : whole + " " + leftover + "/" + IRuleWorld.FULL;
    }

    private static String duration(double milliseconds) {
        return String.format("%.2f", milliseconds);
    }

    private static IChatComponent name(FlowingLiquid liquid) {
        return new ChatComponentTranslation(liquid.still.getUnlocalizedName() + ".name");
    }
}
