package com.snellefiets.daywaterflows.mop;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import com.gtnewhorizon.gtnhlib.keybind.SyncedKeybind;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * While a player holds the sprint key, the mop bucket keeps to a single block. Minecraft only tells the server about
 * sprinting, not about the key, so GTNHLib passes it on.
 */
public final class OneBlockKey {

    // Two suppliers, so that a server never loads the classes of the client
    private static final SyncedKeybind SPRINT = SyncedKeybind
        .createFromMC(() -> () -> Minecraft.getMinecraft().gameSettings.keyBindSprint);

    private OneBlockKey() {}

    /** Both sides number their keys in the order they come, so this has to happen at the same place on both. */
    public static void register() {
        // Loading the class is enough
    }

    /** Only on the server. Machines that click like a player never hold it. */
    static boolean isHeldBy(EntityPlayer player) {
        return player instanceof EntityPlayerMP && SPRINT.isKeyDown(player);
    }

    @SideOnly(Side.CLIENT)
    static String displayName() {
        return GameSettings.getKeyDisplayString(SPRINT.getKeyCode());
    }
}
