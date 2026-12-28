package com.snellefiets.daywaterflows.chat;

import java.util.ArrayDeque;
import java.util.Queue;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daywaterflows.sealing.SealingListener;
import com.snellefiets.daywaterflows.sealing.SealingResult;

/** Says something to everyone in the chat. When a world starts nobody is there yet, then it waits. */
public final class Announcer implements SealingListener {

    private final Queue<IChatComponent> pending = new ArrayDeque<>();

    public void say(IChatComponent text) {
        pending.add(text);
    }

    @Override
    public void sealed(SealingResult result) {
        ChatMessages.report(this::say, result);
    }

    public boolean isAnyoneListening() {
        ServerConfigurationManager all = playerManager();
        return all != null && !all.playerEntityList.isEmpty();
    }

    public void tick() {
        while (!pending.isEmpty() && isAnyoneListening()) {
            playerManager().sendChatMsg(pending.remove());
        }
    }

    private static ServerConfigurationManager playerManager() {
        return MinecraftServer.getServer()
            .getConfigurationManager();
    }
}
