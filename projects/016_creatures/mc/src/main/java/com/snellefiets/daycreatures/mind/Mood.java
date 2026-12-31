package com.snellefiets.daycreatures.mind;

import java.util.Random;

import net.minecraft.nbt.CompoundTag;

/** What an animal is like, and what it needs right now. */
public final class Mood {

    // Names in the saved world, they must never change
    private static final String BOLDNESS = "Boldness";
    private static final String CURIOUSNESS = "Curiousness";
    private static final String HUNGER = "Hunger";
    private static final String CURIOSITY = "Curiosity";
    private static final String TIREDNESS = "Tiredness";

    public final Needs needs = new Needs();
    public Temperament temperament;

    public Mood(Random random) {
        temperament = Temperament.roll(random);
        // Not all of them get hungry at the same moment
        needs.hunger = random.nextFloat() * 0.6F;
        needs.curiosity = random.nextFloat() * 0.6F;
        needs.tiredness = random.nextFloat() * 0.4F;
    }

    public void write(CompoundTag tag) {
        tag.putFloat(BOLDNESS, temperament.boldness);
        tag.putFloat(CURIOUSNESS, temperament.curiousness);
        tag.putFloat(HUNGER, needs.hunger);
        tag.putFloat(CURIOSITY, needs.curiosity);
        tag.putFloat(TIREDNESS, needs.tiredness);
    }

    public void read(CompoundTag tag) {
        temperament = new Temperament(
            read(tag, BOLDNESS, temperament.boldness),
            read(tag, CURIOUSNESS, temperament.curiousness));
        needs.hunger = read(tag, HUNGER, needs.hunger);
        needs.curiosity = read(tag, CURIOSITY, needs.curiosity);
        needs.tiredness = read(tag, TIREDNESS, needs.tiredness);
    }

    private static float read(CompoundTag tag, String name, float otherwise) {
        return tag.contains(name) ? tag.getFloatOr(name, otherwise) : otherwise;
    }

    @Override
    public String toString() {
        return String.format(
            " fear %.2f hunger %.2f curiosity %.2f tired %.2f",
            needs.fear,
            needs.hunger,
            needs.curiosity,
            needs.tiredness);
    }
}
