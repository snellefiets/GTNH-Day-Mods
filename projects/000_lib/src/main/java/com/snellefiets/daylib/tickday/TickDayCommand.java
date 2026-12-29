package com.snellefiets.daylib.tickday;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;

import com.snellefiets.daylib.api.TickDay;
import com.snellefiets.daylib.tickday.network.TickDayNetwork;

/**
 * {@code /tickday now}, {@code /tickday list} and {@code /tickday <seconds>}, for operators and in worlds with
 * cheats.
 */
public final class TickDayCommand extends CommandBase {

    private static final int OPERATOR = 2;
    private static final String TEXT = "daylib.tickday.command.";

    @Override
    public String getCommandName() {
        return "tickday";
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
        if (TickDayTasks.all()
            .isEmpty()) {
            sender.addChatMessage(new ChatComponentTranslation(TEXT + "no_task"));
            return;
        }
        TickDayClock clock = TickDayData.of(MinecraftServer.getServer()).clock;
        if (args[0].equals("now")) {
            clock.force();
            return;
        }
        if (args[0].equals("list")) {
            for (TickDayTasks.Entry entry : TickDayTasks.all()) {
                sender.addChatMessage(new ChatComponentTranslation(TEXT + "entry", entry.priority, entry.modId));
            }
            return;
        }
        int seconds = parseIntBounded(sender, args[0], 1, TickDay.LENGTH / TickDayClock.TICKS_PER_SECOND);
        clock.set(seconds * TickDayClock.TICKS_PER_SECOND);
        TickDayNetwork.sendCountdown(clock.ticksLeft());
        sender.addChatMessage(new ChatComponentTranslation(TEXT + "set", seconds));
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "now", "list") : null;
    }
}
