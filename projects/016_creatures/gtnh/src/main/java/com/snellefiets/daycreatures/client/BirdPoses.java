package com.snellefiets.daycreatures.client;

import net.minecraft.util.MathHelper;

import com.snellefiets.daycreatures.bird.BirdAppearance;
import com.snellefiets.daycreatures.bird.BirdPose;
import com.snellefiets.daycreatures.bird.EntityWinged;

/** Where every part of a bird is at one moment. Angles in radians, the rest in pixels. */
final class BirdPoses {

    /** Everything a pose depends on. */
    static final class Moment {

        /** A number that is different for every bird, so they do not all move the same way. */
        final int salt;
        /** In seconds. */
        final float time;
        /** Since it last moved, in seconds. */
        final float still;
        final float hop;
        /** Since it began to call, in seconds, negative if it is silent. */
        final float call;
        final float way;
        /** Upwards. */
        final float climb;
        /** How far it has turned its head to the right, for those that do that by themselves. */
        final float turned;

        Moment(EntityWinged bird, float partialTicks, float way, float[] looks) {
            BirdAppearance appearance = bird.appearance();
            salt = bird.getEntityId() % 1000;
            time = (bird.ticksExisted + partialTicks) / TICKS + salt * 0.37F;
            still = appearance.still(partialTicks) / TICKS;
            hop = appearance.hop(partialTicks);
            call = appearance.call(partialTicks) / TICKS;
            this.way = way;
            turned = turned(looks[0]);
            climb = -looks[1] * PI / 180;
        }
    }

    private static final float TICKS = 20;
    private static final float PI = (float) Math.PI;

    /** Seconds from the last hop to the first peck, and how long it pecks. */
    private static final float BEFORE_PECKING = 0.25F;
    private static final float PECKING = 1.4F;
    private static final int PECKS = 3;
    private static final float CAWING = 1.4F;
    private static final float HOOTING = 3;
    /** An owl sits so upright that its tail would touch the ground, in pixels. */
    private static final float ON_ITS_TOES = 0.5F;
    /** From here on it goes down so steeply that it is landing, in radians. */
    private static final float LANDS_FROM = 0.45F;
    private static final float LANDS_FULLY = 0.4F;

    private final BirdShape shape;

    float lift;
    float body;
    float neck;
    float head;
    float look;
    float tilt;
    float tail;
    boolean isSpread;
    float flap;
    float tip;
    float legs;
    float gap;
    /** How far it draws its head in. */
    float duck;

    BirdPoses(BirdShape shape) {
        this.shape = shape;
    }

    void set(BirdPose pose, Moment moment) {
        clear();
        switch (pose) {
            case SIT -> sit(moment);
            case PREEN -> preen(moment);
            case SLEEP -> sleep(moment);
            case GROUND -> ground(moment);
            case FLY -> fly(moment);
            case EAT -> eat(moment);
        }
    }

    private void clear() {
        lift = body = neck = head = look = tilt = tail = flap = tip = legs = gap = duck = 0;
        isSpread = false;
    }

    /** @param part how much of this pose, the rest is the other one */
    void mixWith(BirdPoses other, float part) {
        lift = mix(other.lift, lift, part);
        body = mix(other.body, body, part);
        head = mix(other.head, head, part);
        look = mix(other.look, look, part);
        tilt = mix(other.tilt, tilt, part);
        tail = mix(other.tail, tail, part);
        legs = mix(other.legs, legs, part);
        gap = mix(other.gap, gap, part);
        duck = mix(other.duck, duck, part);
    }

    /**
     * @param headYaw compared to the body, in degrees. After a few circles it can be any number of turns too much
     * @return the same direction the short way round, in radians
     */
    static float turned(float headYaw) {
        return MathHelper.wrapAngleTo180_float(headYaw) * PI / 180;
    }

    private static float mix(float before, float now, float part) {
        return before + (now - before) * part;
    }

    private static float sin(float angle) {
        return (float) Math.sin(angle);
    }

    private static float smooth(float part) {
        float inside = Math.max(0, Math.min(1, part));
        return inside * inside * (3 - 2 * inside);
    }

    /** From 0 to 1, the same for the same numbers. */
    static float noise(int a, int b) {
        double value = Math.sin(a * 127.1 + b * 311.7 + 522.9) * 43758.5453;
        return (float) (value - Math.floor(value));
    }

    /** Quick turns of the head, then still, as birds do. */
    private static float glance(float time, float every, int salt) {
        int count = (int) (time / every);
        float before = noise(count - 1, salt) * 2 - 1;
        float now = noise(count, salt) * 2 - 1;
        return mix(before, now, smooth((time - count * every) / 0.12F));
    }

    private void sit(Moment moment) {
        if (shape == BirdShape.OWL) {
            watch(moment);
            return;
        }
        boolean isCrow = shape == BirdShape.CROW;
        // A small bird bows every now and then, a crow does when it caws
        float dip = isCrow ? 0 : Math.max(0, sin(moment.time * 2.1F) - 0.86F) * 5;
        float caw = isCrow && moment.call >= 0 && moment.call < CAWING ? Math.abs(sin(moment.call * 4.5F)) : 0;
        body = shape.upright - dip * 0.5F - caw * 0.2F;
        head = -shape.upright + dip * 0.4F + caw * 0.35F;
        look = glance(moment.time, 1.1F, moment.salt + 1);
        tilt = glance(moment.time, 1.7F, moment.salt + 4) * 0.45F;
        tail = -dip * 0.6F - caw * 0.25F;
    }

    /** An owl only turns its head. */
    private void watch(Moment moment) {
        lift = ON_ITS_TOES;
        body = shape.upright;
        head = -shape.upright;
        look = -moment.turned;
        tilt = glance(moment.time, 4.3F, moment.salt + 4) * 0.3F;
        if (moment.call >= 0 && moment.call < HOOTING) head -= Math.abs(sin(moment.call * 2.2F)) * 0.12F;
    }

    /** It holds on to its catch with the claws and tears at it. */
    private void eat(Moment moment) {
        float deep = (float) Math.pow(Math.max(0, sin(moment.time * 2.4F)), 0.5);
        body = mix(shape.upright, 0.25F, deep);
        head = -mix(shape.upright, 0.95F, deep) - sin(moment.time * 17) * 0.07F * deep;
        tail = -0.1F * deep;
    }

    /** The beak goes through the feathers of one wing. */
    private void preen(Moment moment) {
        int side = moment.salt % 2 * 2 - 1;
        body = shape.upright * 0.6F;
        head = -0.5F + sin(moment.time * 13) * 0.1F;
        look = side * (1.9F + sin(moment.time * 2.3F) * 0.25F);
        tilt = side * 0.3F;
    }

    /** Crouched, with the beak on its back. */
    private void sleep(Moment moment) {
        if (shape == BirdShape.OWL) {
            lift = ON_ITS_TOES;
            body = shape.upright + sin(moment.time * 1.2F) * 0.02F;
            head = -shape.upright - 0.12F;
            return;
        }
        body = shape.upright * 0.3F + sin(moment.time * 1.5F) * 0.02F;
        lift = -shape.leg * 0.5F;
        legs = 0.6F;
        head = -0.25F;
        look = (moment.salt % 2 * 2 - 1) * 2.7F;
    }

    /** Robin and tit hop, a crow walks. In between they peck. */
    private void ground(Moment moment) {
        boolean isCrow = shape == BirdShape.CROW;
        if (isCrow && moment.still < BEFORE_PECKING) {
            body = 0.2F;
            head = -0.2F + sin(moment.way * 2.2F) * 0.12F;
            gap = sin(moment.way * 1.1F) * 0.6F;
        } else if (moment.hop < 1) {
            float air = sin(moment.hop * PI);
            lift = air * 5;
            body = shape.upright - air * 0.25F;
            head = -shape.upright + air * 0.2F;
            legs = air * 0.5F;
        } else if (moment.still < BEFORE_PECKING + PECKING) {
            peck((moment.still - BEFORE_PECKING) / PECKING, isCrow ? 0.6F : 0.4F);
        } else {
            sit(moment);
        }
    }

    private void peck(float part, float down) {
        float deep = part < 0 ? 0 : (float) Math.pow(Math.max(0, sin(part * PECKS * PI)), 0.6);
        lift = -deep * down;
        body = shape.upright * (1 - deep) - deep * 0.85F;
        head = -shape.upright * (1 - deep) - deep * 0.35F;
        tail = deep * 0.2F;
    }

    private void fly(Moment moment) {
        float landing = smooth((-moment.climb - LANDS_FROM) / LANDS_FULLY);
        beat(moment.time, landing);
        lift *= 1 - landing;
        float climb = landing > 0 ? 0 : Math.max(-0.6F, Math.min(1, moment.climb));
        body = climb * 0.5F + landing * 0.75F;
        head = -climb * 0.4F - landing * 0.6F;
        tail = landing * 0.5F;
        legs = mix(-1.5F, 0.45F, landing);
        if (shape == BirdShape.OWL) duck = 2.5F * (1 - landing);
    }

    /** One wing beat of its kind. */
    void beat(float time, float landing) {
        isSpread = true;
        switch (shape) {
            case ROBIN -> robinBeats(time);
            case BLUE_TIT -> blueTitBeats(time, landing > 0.05F);
            case CROW -> crowBeats(landing > 0.05F ? time % 0.5F : time);
            case WILD_GOOSE -> gooseBeats(time);
            case OWL -> owlBeats(landing > 0.05F ? time % 0.8F : time);
        }
        flap += landing * 0.25F;
    }

    private void robinBeats(float time) {
        flap = sin(time * 58) * 0.95F + 0.1F;
        tip = sin(time * 58 - 0.8F) * 0.5F;
        lift = sin(time * 5) * 1.2F;
    }

    /** Beats, then folds its wings for a moment: that is what makes the flight go in waves. */
    private void blueTitBeats(float time, boolean isLanding) {
        float wave = time / 0.95F % 1;
        isSpread = isLanding || wave < 0.55F;
        flap = sin(time * 78) + 0.1F;
        tip = sin(time * 78 - 0.8F) * 0.5F;
        lift = sin((wave - 0.05F) * 2 * PI) * 5;
    }

    /** Three beats, then it sails for a second. */
    private void crowBeats(float time) {
        float part = time % 3.1F;
        boolean beats = part < 2.1F;
        float angle = part * 2 * PI * 3 / 2.1F;
        float strength = beats ? Math.min(1, Math.min(part, 2.1F - part) * 5) : 0;
        flap = sin(angle) * 0.62F * strength + 0.12F;
        tip = sin(angle - 1) * 0.4F * strength - 0.06F;
        lift = beats ? 0 : -sin((part - 2.1F) * PI) * 1.5F;
    }

    /** A few slow beats, then it glides, that is why nobody hears it. */
    private void owlBeats(float time) {
        float part = time % 3.6F;
        float strength = Math.max(0, Math.min(1, Math.min(part, 1.7F - part) * 4));
        float angle = part * 2 * PI * 2.6F;
        flap = sin(angle) * 0.55F * strength + 0.16F;
        tip = sin(angle - 1.1F) * 0.45F * strength - 0.05F;
        lift = -sin(angle) * 0.7F * strength;
    }

    private void gooseBeats(float time) {
        float angle = time * 2 * PI * 2.4F;
        flap = sin(angle) * 0.55F + 0.1F;
        tip = sin(angle - 1.1F) * 0.5F - 0.05F;
        lift = -sin(angle) * 0.8F;
        legs = -1.5F;
    }
}
