package com.snellefiets.daylift.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MovementInput;

import com.snellefiets.daylift.DayLiftConfig;
import com.snellefiets.daylift.network.ControlPacket;
import com.snellefiets.daylift.network.LiftNetwork;
import com.snellefiets.daylift.platform.EntityPlatform;
import com.snellefiets.daylift.ride.KeyReports;
import com.snellefiets.daylift.ride.Prediction;
import com.snellefiets.daylift.ride.PressedKeys;
import com.snellefiets.daylift.ride.RiderInput;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Reads W, A, S, D and Shift while the own player is riding, and sends changes to the server. */
public class PlatformControls {

    private final KeyReports reports = new KeyReports();

    /** Fired for every single key event, also for those that piled up while the game hung. */
    @SubscribeEvent
    public void onInput(InputEvent event) {
        GameSettings keys = Minecraft.getMinecraft().gameSettings;
        reports.tap(axis(keys.keyBindForward, keys.keyBindBack), axis(keys.keyBindLeft, keys.keyBindRight));
    }

    private static int axis(KeyBinding positive, KeyBinding negative) {
        return (positive.getIsKeyPressed() ? 1 : 0) - (negative.getIsKeyPressed() ? 1 : 0);
    }

    @SubscribeEvent
    public void afterTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerSP player)) return;
        if (!(player.ridingEntity instanceof EntityPlatform platform)) {
            reports.releaseAll();
            return;
        }
        MovementInput input = player.movementInput;
        int forward = (int) Math.signum(input.moveForward);
        int side = (int) Math.signum(input.moveStrafe);
        PressedKeys now = new PressedKeys(forward, side, input.sneak);
        // Shift gets stuck here, otherwise Minecraft dismounts the rider at once even in the middle of the ride
        input.sneak = false;
        Prediction prediction = platform.shownRide()
            .prediction();
        if (prediction.isKnown()) {
            send(now, player, prediction);
        } else {
            reports.forgetTaps();
        }
    }

    private void send(PressedKeys now, EntityPlayerSP player, Prediction prediction) {
        PressedKeys before = reports.held();
        for (PressedKeys keys : reports.next(now)) {
            prediction.keysChanged(before, keys);
            before = keys;
            RiderInput input = new RiderInput(
                keys,
                player.rotationYaw,
                DayLiftConfig.Ride.turnView,
                prediction.position());
            LiftNetwork.CHANNEL.sendToServer(new ControlPacket(input));
        }
    }
}
