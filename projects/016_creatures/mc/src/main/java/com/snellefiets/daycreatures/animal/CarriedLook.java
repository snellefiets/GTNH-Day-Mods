package com.snellefiets.daycreatures.animal;

import java.util.function.BooleanSupplier;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.StandardLookControl;

/** Minecraft levels every head at the end of a tick. As long as somebody else moves the animal it keeps its angles. */
public final class CarriedLook extends StandardLookControl {

    private final BooleanSupplier isCarried;

    public CarriedLook(Mob animal, BooleanSupplier isCarried) {
        super(animal);
        this.isCarried = isCarried;
    }

    @Override
    public void tick() {
        if (!isCarried.getAsBoolean()) super.tick();
    }
}
