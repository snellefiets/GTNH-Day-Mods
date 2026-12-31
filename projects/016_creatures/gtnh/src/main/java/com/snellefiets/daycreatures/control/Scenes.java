package com.snellefiets.daycreatures.control;

import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.life.Forecast;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.order.CreatureEvents;
import com.snellefiets.daycreatures.order.Reports;
import com.snellefiets.daycreatures.order.Steerable;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daylib.api.control.Things;
import com.snellefiets.daylib.api.control.WorldCommand;
import com.snellefiets.daylib.api.service.ArgSpec;
import com.snellefiets.daylib.api.service.Args;

/** Sets the stage: puts animals into the world, takes them away, and lets time pass for them. */
final class Scenes {

    private static final String KIND = "kind";
    private static final String COUNT = "count";
    private static final String NEAR = "near";
    private static final String BLOCKS = "blocks";
    private static final String PERCENT = "percent";
    private static final String ROUNDS = "rounds";
    private static final int USUAL_DISTANCE = 6;
    private static final int TRIES = 24;
    /** Up or down from there, in blocks. */
    private static final int STEEPEST = 8;

    private Scenes() {}

    static List<WorldCommand> all() {
        return Arrays.asList(
            new WorldCommand(
                "spawn",
                "Puts new animals on the ground near somebody or a place. They are adults, neither hungry nor full. They are gone when nobody steers any more",
                new ArgSpec().word(KIND, "which", Kinds.ALL.toArray(new String[0]))
                    .whole(COUNT, 1, 10, "1 if missing")
                    .text(NEAR, Orders.NAME_LENGTH, "a thing")
                    .whole(BLOCKS, 2, 48, "so far from there, 6 if missing")
                    .optional(COUNT)
                    .optional(BLOCKS),
                (world, thing, args) -> spawn(world, args)),
            new WorldCommand(
                "remove",
                "Takes it out of the world for good, without a trace",
                new ArgSpec(),
                (world, thing, args) -> remove(world, thing)).forThings(Kinds.ALL),
            new WorldCommand(
                "feed",
                "Sets how well fed it is, 0 is starved and 100 full",
                new ArgSpec().whole(PERCENT, 0, 100),
                Scenes::feed).forThings(Kinds.FED),
            new WorldCommand(
                "next_round",
                "Lets one round of life pass at once instead of after 20 minutes: they eat, move, have young, die",
                new ArgSpec(),
                (world, thing, args) -> nextRound(world)),
            new WorldCommand(
                "forecast",
                "Calculates many rounds of life for all species in six made-up countries, with the settings as they are "
                    + "now. Changes nothing in this world. The answer comes as the event forecast after a few seconds",
                new ArgSpec().whole(ROUNDS, 20, 400),
                (world, thing, args) -> Forecast.start(args.whole(ROUNDS), Scenes::tellForecast)));
    }

    private static String spawn(World world, Args args) {
        Entity near = Things.find(world, args.text(NEAR));
        if (near == null) return args.text(NEAR) + " is not here";
        int distance = args.has(BLOCKS) ? args.whole(BLOCKS) : USUAL_DISTANCE;
        int count = args.has(COUNT) ? args.whole(COUNT) : 1;
        for (int i = 0; i < count; i++) {
            double[] feet = spot(near, distance);
            if (feet == null) return i == 0 ? "no free ground there" : "only " + i + " of them found free ground";
            put(Kinds.create(args.text(KIND), world), feet);
        }
        return null;
    }

    /** On the ground, about so far away. */
    private static double[] spot(Entity near, int distance) {
        World world = near.worldObj;
        for (int i = 0; i < TRIES; i++) {
            double angle = world.rand.nextDouble() * Math.PI * 2;
            double far = distance * (0.75 + world.rand.nextDouble() / 2);
            int x = (int) Math.floor(near.posX + Math.cos(angle) * far);
            int z = (int) Math.floor(near.posZ + Math.sin(angle) * far);
            int y = Spots.ground(Wildlife.of(world).look, x, z);
            if (y >= BlockLook.BOTTOM && Math.abs(y - near.posY) <= STEEPEST) {
                return new double[] { x + 0.5, y, z + 0.5 };
            }
        }
        return null;
    }

    private static void put(EntitySmallAnimal animal, double[] feet) {
        World world = animal.worldObj;
        animal.setLocationAndAngles(feet[0], feet[1], feet[2], world.rand.nextFloat() * 360, 0);
        animal.rotationYawHead = animal.renderYawOffset = animal.rotationYaw;
        animal.beGuest();
        world.spawnEntityInWorld(animal);
    }

    private static String remove(World world, String thing) {
        Entity animal = Things.find(world, thing);
        if (!(animal instanceof Steerable)) return Orders.GONE;
        animal.setDead();
        return null;
    }

    private static String feed(World world, String thing, Args args) {
        Entity animal = Things.find(world, thing);
        if (!(animal instanceof Inhabitant)) return Orders.GONE;
        ((Inhabitant) animal).life()
            .vitals().fed = args.whole(PERCENT) / 100F;
        return null;
    }

    private static String nextRound(World world) {
        if (!LifeTask.goesOn(world)) return "here they do not age, only in the Overworld and with lifeCycle on";
        LifeTask.newRound(world);
        return null;
    }

    private static void tellForecast(Object[] namesAndValues) {
        Reports.tellAll(CreatureEvents.FORECAST, namesAndValues);
    }

    /** Everything that came with a command is gone. */
    static void clear(World world) {
        for (Object o : world.loadedEntityList) {
            if (o instanceof EntitySmallAnimal animal && animal.isGuest()) animal.setDead();
        }
    }
}
