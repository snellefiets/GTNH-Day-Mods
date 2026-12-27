package com.snellefiets.daylib.tickbreak;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;

import com.snellefiets.daylib.api.Tickbreak;
import com.snellefiets.daylib.tickbreak.network.TickbreakNetwork;

/**
 * {@code /tickbreak now}, {@code /tickbreak list} and {@code /tickbreak <seconds>}, for operators and in worlds with
 * cheats.
 */
public final class TickbreakCommand extends CommandBase {

    private static final int OPERATOR = 2;
    private static final String TEXT = "daylib.tickbreak.command.";

    @Override
    public String getCommandName() {
        return "tickbreak";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return OPERATOR;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return TEXT + "usage";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length != 1) throw new WrongUsageException(getCommandUsage(sender));
        if (TickbreakTasks.all()
            .isEmpty()) {
            sender.addChatMessage(new ChatComponentTranslation(TEXT + "no_task"));
            return;
        }
        TickbreakClock clock = TickbreakData.of(MinecraftServer.getServer()).clock;
        if (args[0].equals("now")) {
            clock.force();
            return;
        }
        if (args[0].equals("list")) {
            for (TickbreakTasks.Entry entry : TickbreakTasks.all()) {
                sender.addChatMessage(
                    new ChatComponentTranslation(
                        TEXT + "entry",
                        entry.priority,
                        entry.modId,
                        new ChatComponentTranslation(entry.task.text())));
            }
            return;
        }
        int seconds = parseIntBounded(sender, args[0], 1, Tickbreak.LENGTH / TickbreakClock.TICKS_PER_SECOND);
        clock.set(seconds * TickbreakClock.TICKS_PER_SECOND);
        TickbreakNetwork.sendCountdown(clock.ticksLeft());
        sender.addChatMessage(new ChatComponentTranslation(TEXT + "set", seconds));
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "now", "list") : null;
    }
}
