package com.snellefiets.daywaterflows.command;

import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.daywaterflows.chat.ChatMessages;
import com.snellefiets.daywaterflows.sealing.SealingListener;
import com.snellefiets.daywaterflows.sealing.SealingResult;

/** Tells whoever has entered the command. Two for the same sender are equal. */
final class SenderListener implements SealingListener {

    private final ICommandSender sender;

    SenderListener(ICommandSender sender) {
        this.sender = sender;
    }

    @Override
    public void sealed(SealingResult result) {
        ChatMessages.report(sender::addChatMessage, result);
    }

    /** A player who has logged in again is a new object, but still the same player. */
    @Override
    public boolean equals(Object other) {
        return other instanceof SenderListener listener && isSame(sender, listener.sender);
    }

    private static boolean isSame(ICommandSender one, ICommandSender other) {
        return one == other || one instanceof EntityPlayer && other instanceof EntityPlayer
            && ((EntityPlayer) one).getUniqueID()
                .equals(((EntityPlayer) other).getUniqueID());
    }

    @Override
    public int hashCode() {
        return sender.getCommandSenderName()
            .hashCode();
    }
}
