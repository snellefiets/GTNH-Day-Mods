package com.snellefiets.daycreatures.client;

import java.util.Locale;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.snellefiets.daycreatures.BirdsConfig;
import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.bird.BirdKind;
import com.snellefiets.daycreatures.bird.BirdPose;
import com.snellefiets.daycreatures.bird.CallTimer;
import com.snellefiets.daycreatures.bird.EntityWinged;
import com.snellefiets.daycreatures.goose.GooseFlock;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Decides which bird can be heard and when. */
public final class VoiceBox {

    private static final ResourceLocation WINGS = new ResourceLocation("mob.bat.takeoff");

    // How far one can hear them, in blocks
    private static final double SMALL_REACH = 16;
    private static final double CROW_REACH = 32;
    private static final double OWL_REACH = 48;
    private static final double GOOSE_REACH = 80;
    // An owl hoots at night. Only the server knows for sure when that is, so it goes by the time of the day
    private static final int DAY = 24000;
    private static final int DUSK = 13000;
    private static final int DAWN = 23000;

    private static final float VOICE = 0.35F;
    private static final float WING_BEAT = 0.12F;
    private static final float SMALL_WINGS = 1.7F;
    private static final float CROW_WINGS = 0.8F;

    private final CallTimer timer = new CallTimer(new Random());

    public static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(new VoiceBox());
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        WorldClient world = minecraft.theWorld;
        if (event.phase != TickEvent.Phase.END || world == null || minecraft.isGamePaused()) return;
        if (BirdsConfig.voices <= 0) return;
        timer.tick();
        for (Object o : world.loadedEntityList) if (o instanceof EntityWinged) listen((EntityWinged) o);
        for (Object o : world.weatherEffects) if (o instanceof GooseFlock) honk((GooseFlock) o);
    }

    private void listen(EntityWinged bird) {
        // Taken in any case, otherwise one would hear it much later when coming closer
        boolean scolds = bird.appearance()
            .takeScolding();
        Entity listener = Minecraft.getMinecraft().renderViewEntity;
        double reach = reach(bird.kind);
        if (listener == null || listener.getDistanceSqToEntity(bird) > reach * reach) return;
        BirdPose pose = bird.getPose();
        // Nobody hears an owl take off
        if (pose == BirdPose.FLY && bird.kind != BirdKind.OWL
            && bird.appearance()
                .hasJustChanged()) {
            play(new Voice(bird, WINGS, SMALL_REACH, WING_BEAT).pitch(bird.kind.isCrow() ? CROW_WINGS : SMALL_WINGS));
        }
        if (scolds) play(new Voice(bird, alarm(bird.kind), reach, VOICE));
        float called = bird.appearance()
            .call(0);
        if (!isAwake(bird) || !timer.lets(called)) return;
        bird.appearance()
            .beginCall();
        play(new Voice(bird, voice(bird.kind), reach, VOICE));
    }

    private static double reach(BirdKind kind) {
        if (kind == BirdKind.OWL) return OWL_REACH;
        return kind.isCrow() ? CROW_REACH : SMALL_REACH;
    }

    private static boolean isAwake(EntityWinged bird) {
        long time = bird.worldObj.getWorldTime() % DAY;
        boolean isNight = time >= DUSK && time < DAWN;
        return bird.getPose() != BirdPose.SLEEP && (isNight || bird.kind != BirdKind.OWL);
    }

    private void honk(GooseFlock flock) {
        if (!timer.letsGeese()) return;
        play(new Voice(flock, voice("wild_goose"), GOOSE_REACH, VOICE));
    }

    private static ResourceLocation voice(BirdKind kind) {
        return voice(
            kind.name()
                .toLowerCase(Locale.ROOT));
    }

    /** A crow caws no matter why. */
    private static ResourceLocation alarm(BirdKind kind) {
        if (kind.isCrow()) return voice(kind);
        return voice(kind == BirdKind.ROBIN ? "robin_alarm" : "blue_tit_alarm");
    }

    private static ResourceLocation voice(String name) {
        return new ResourceLocation(DayCreatures.MOD_ID, name);
    }

    private static void play(Voice voice) {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(voice);
    }
}
