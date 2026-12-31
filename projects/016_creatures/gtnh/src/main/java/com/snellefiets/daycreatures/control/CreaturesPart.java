package com.snellefiets.daycreatures.control;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.ground.MannersSettings;
import com.snellefiets.daycreatures.life.HabitsSettings;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Vitals;
import com.snellefiets.daycreatures.order.CreatureEvents;
import com.snellefiets.daycreatures.order.Doing;
import com.snellefiets.daycreatures.order.Reports;
import com.snellefiets.daycreatures.order.Steerable;
import com.snellefiets.daylib.api.control.IWorldPart;
import com.snellefiets.daylib.api.control.Sight;
import com.snellefiets.daylib.api.control.WorldCommand;
import com.snellefiets.daylib.api.control.WorldControl;
import com.snellefiets.daylib.api.control.WorldSetting;

/** All animals of this mod, for whoever wants to watch and steer them. */
public final class CreaturesPart implements IWorldPart {

    private static final String ABOUT = "All wild animals of the mod Day Creatures. Each one has a home, gets hungry, "
        + "is afraid of humans who come close or run, and of those that hunt it. Every 20 minutes of play a round of life "
        + "passes: they eat, stay or move away, have young, starve or die of old age. Foxes hunt mice, hares and "
        + "squirrels, owls hunt mice, crows eat what is left. Deer live in small herds and run away together. "
        + "doing is one of: "
        + Doing.WORDS
        + ". It follows an order if order is there. walked_10s: all blocks it moved within the last 10 seconds, "
        + "got_10s: how far that took it from where it was. target: x and z of where it is going. "
        + "danger_distance: blocks to whom it flees from. fed: 0 starved, 100 full. age: in rounds, young until 2. "
        + "home: x and z of the middle of where it lives, home_distance: blocks to there.";

    private final Observer observer = new Observer();
    private final List<WorldCommand> commands = new ArrayList<>(Orders.all());
    private final List<WorldSetting> settings = new ArrayList<>(MannersSettings.all());

    private CreaturesPart() {
        commands.addAll(Scenes.all());
        settings.addAll(HabitsSettings.all());
    }

    public static void register() {
        CreaturesPart part = new CreaturesPart();
        part.observer.register();
        WorldControl.register(DayCreatures.MOD_ID, part);
    }

    @Override
    public String about() {
        return ABOUT;
    }

    @Override
    public Map<String, String> events() {
        return CreatureEvents.all();
    }

    @Override
    public List<WorldCommand> commands() {
        return commands;
    }

    @Override
    public List<WorldSetting> settings() {
        return settings;
    }

    @Override
    public void show(World world, Consumer<Sight> into) {
        for (Object o : world.loadedEntityList) {
            if (o instanceof Steerable && !((Entity) o).isDead) into.accept(sight((Entity & Steerable) o));
        }
    }

    private <T extends Entity & Steerable> Sight sight(T animal) {
        Sight sight = new Sight(Reports.nameOf(animal), animal.kindName(), animal);
        sight.with("doing", animal.doing());
        observer.watched(animal)
            .describe(sight);
        Entity threat = animal.threat();
        if (threat != null) {
            sight.with("flees_from", Reports.nameOf(threat))
                .with("danger_distance", Math.round(animal.getDistanceToEntity(threat)));
        }
        if (animal instanceof EntitySmallAnimal body) body(sight, body);
        if (animal instanceof Inhabitant inhabitant) life(sight, animal, inhabitant);
        animal.describe(sight);
        return sight;
    }

    private static void body(Sight sight, EntitySmallAnimal animal) {
        sight.with("health", Math.round(animal.getHealth() * 10) / 10.0)
            .with("max_health", Math.round(animal.getMaxHealth()));
        // Only what is unusual, there are many of them
        if (animal.isInWater()) sight.with("in_water", true);
        if (!animal.isWild()) sight.with("has_a_name", true);
    }

    private static void life(Sight sight, Entity animal, Inhabitant inhabitant) {
        Vitals vitals = inhabitant.life()
            .vitals();
        double[] home = inhabitant.life()
            .home();
        sight.with("fed", Math.round(vitals.fed * 100))
            .with("age", vitals.age)
            .with("home", new long[] { Math.round(home[0]), Math.round(home[1]) })
            .with("home_distance", Math.round(Math.hypot(animal.posX - home[0], animal.posZ - home[1])));
    }

    @Override
    public void release() {
        for (World world : MinecraftServer.getServer().worldServers) {
            for (Object o : world.loadedEntityList) if (o instanceof Steerable) ((Steerable) o).stop();
            Scenes.clear(world);
        }
    }
}
