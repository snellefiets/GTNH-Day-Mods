package com.snellefiets.daycreatures.client;

import java.util.Locale;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.bird.BirdKind;
import com.snellefiets.daycreatures.bird.BirdPose;
import com.snellefiets.daycreatures.bird.CallTimer;
import com.snellefiets.daycreatures.bird.EntityWinged;
import com.snellefiets.daycreatures.goose.EntityWildGeese;

/** Decides which bird can be heard and when. */
public final class VoiceBox {

    private static final Identifier WINGS = Identifier.withDefaultNamespace("entity.bat.takeoff");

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

    private static final VoiceBox ALL = new VoiceBox();

    private final CallTimer timer = new CallTimer(new Random());

    private VoiceBox() {}

    /** Once per tick of the client. */
    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel world = minecraft.level;
        if (world != null && !minecraft.isPaused()) ALL.tick(world);
    }

    private void tick(ClientLevel world) {
        timer.tick();
        for (Entity one : world.entitiesForRendering()) {
            if (one instanceof EntityWinged bird) listen(bird);
            if (one instanceof EntityWildGeese flock && flock.route() != null) honk(flock);
        }
    }

    private void listen(EntityWinged bird) {
        // Taken in any case, otherwise one would hear it much later when coming closer
        boolean scolds = bird.appearance()
            .takeScolding();
        Entity listener = Minecraft.getInstance()
            .getCameraEntity();
        double reach = reach(bird.kind);
        if (listener == null || listener.distanceToSqr(bird) > reach * reach) return;
        BirdPose pose = bird.pose();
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
        long time = bird.level()
            .getOverworldClockTime() % DAY;
        boolean isNight = time >= DUSK && time < DAWN;
        return bird.pose() != BirdPose.SLEEP && (isNight || bird.kind != BirdKind.OWL);
    }

    private void honk(EntityWildGeese flock) {
        if (!timer.letsGeese()) return;
        play(new Voice(flock, voice("wild_goose"), GOOSE_REACH, VOICE).from(() -> {
            double[] leader = flock.leader(0);
            return new Vec3(leader[0], leader[1], leader[2]);
        }));
    }

    private static Identifier voice(BirdKind kind) {
        return voice(
            kind.name()
                .toLowerCase(Locale.ROOT));
    }

    /** A crow caws no matter why. */
    private static Identifier alarm(BirdKind kind) {
        if (kind.isCrow()) return voice(kind);
        return voice(kind == BirdKind.ROBIN ? "robin_alarm" : "blue_tit_alarm");
    }

    private static Identifier voice(String name) {
        return DayCreatures.id(name);
    }

    private static void play(Voice voice) {
        Minecraft.getInstance()
            .getSoundManager()
            .play(voice);
    }
}
