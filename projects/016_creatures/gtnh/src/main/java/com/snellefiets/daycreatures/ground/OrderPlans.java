package com.snellefiets.daycreatures.ground;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.place.Landing;
import com.snellefiets.daycreatures.place.Walker.Gait;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.BlockLook;

/** Turns an order into what an animal does one after the other. */
final class OrderPlans {

    static final String NO_LANDING = "there is no safe place to land in this direction";

    // In blocks
    private static final double THERE = 1;
    private static final double CLOSE_ENOUGH = 2.5;
    private static final double ANYWHERE = 100;

    private final EntityGroundAnimal animal;

    OrderPlans(EntityGroundAnimal animal) {
        this.animal = animal;
    }

    /** @throws IllegalArgumentException with the reason if that is not possible */
    List<Act> make(Order order) {
        return switch (order.kind) {
            case GO_TO -> one(moves().to(() -> order.place, new Gait(speed(order), THERE, CLOSE_ENOUGH)));
            case STAY_NEAR -> Arrays.asList(
                moves().to(
                    () -> moves().near(order.place, order.blocks),
                    new Gait(animal.manners.strolls, THERE, ANYWHERE)),
                moves().linger());
            case FOLLOW -> one(new FollowAct(animal, order));
            case FLEE -> moves().flee(order.enemyOf(animal), order);
            case LEAP -> one(leap(order));
            case HUNT -> hunt(order);
            case REST -> one(moves().stay(GroundPose.CROUCH));
            case EAT -> moves().eat();
            case LOOK_AT -> one(moves().watch(GroundPose.SIT, order.other));
        };
    }

    private static List<Act> one(Act act) {
        return Collections.singletonList(act);
    }

    private Moves moves() {
        return animal.moves();
    }

    private double speed(Order order) {
        return order.hurries ? animal.manners.flees : animal.manners.travels;
    }

    private BlockLook look() {
        return Wildlife.of(animal.worldObj).look;
    }

    private Act leap(Order order) {
        Entity enemy = order.enemyOf(animal);
        if (animal.swims()) throw new IllegalArgumentException("it is in the water");
        // A hit, for example, throws it into the air
        if (!animal.onGround) return new LaterAct(animal, () -> animal.onGround, () -> leapFrom(enemy, order.blocks));
        Act leap = leapFrom(enemy, order.blocks);
        if (leap == null) throw new IllegalArgumentException(NO_LANDING);
        return leap;
    }

    /** {@code null} if it cannot land anywhere. */
    private Act leapFrom(Entity enemy, int blocks) {
        double away = Math.atan2(animal.posZ - enemy.posZ, animal.posX - enemy.posX);
        double[] feet = { animal.posX, animal.posY, animal.posZ };
        double[] there = new Landing(look(), feet, animal.manners.deepestStep).beyond(animal.room(), away, blocks);
        return there == null ? null : LeapAct.to(animal, there);
    }

    private List<Act> hunt(Order order) {
        Hunt hunt = animal.hunt();
        if (hunt == null || hunt.isCarrying()) throw new IllegalArgumentException("it has something to eat");
        Species prey = order.other instanceof Inhabitant other ? other.species() : null;
        boolean isPrey = prey == Species.HEDGEHOG || prey != null && animal.species()
            .gain(prey) > 0;
        if (!isPrey) throw new IllegalArgumentException("it does not hunt that");
        if (!hunt.takeOn(order.other)) throw new IllegalArgumentException("it is out of reach");
        return GroundPlans.hunt((EntityFox) animal);
    }
}
