package com.snellefiets.daycreatures.ground;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

import com.snellefiets.daylib.api.control.WorldSetting;

/** How the animals of the ground move and when they run, to be changed while the game runs. */
public final class MannersSettings {

    private static final int FURTHEST = 64;
    private static final double FASTEST = 3;

    private final List<WorldSetting> settings = new ArrayList<>();
    private final String prefix;

    private MannersSettings(Manners manners) {
        prefix = manners.species.name + ".";
        fear(manners);
        flight(manners);
        speeds(manners);
    }

    public static List<WorldSetting> all() {
        List<WorldSetting> all = new ArrayList<>();
        for (Manners manners : new Manners[] { Manners.DEER, Manners.HARE, Manners.MOUSE, Manners.HEDGEHOG,
            Manners.OTTER, Manners.FOX }) {
            all.addAll(new MannersSettings(manners).settings);
        }
        return all;
    }

    private void fear(Manners manners) {
        Wariness human = manners.wariness;
        blocks("watches_at", "It looks at a walking human this close", () -> human.watches, to -> human.watches = to);
        blocks("hides_at", "It ducks from a walking human this close", () -> human.ducks, to -> human.ducks = to);
        blocks(
            "flees_at",
            "It runs from a walking human this close. One who runs may be 1.6 times as far away, "
                + "one who sneaks or stands still only 0.4 times",
            () -> human.flees,
            to -> human.flees = to);
        Wariness hunter = manners.hunted;
        if (hunter == null) return;
        blocks(
            "flees_hunter_at",
            "It runs from somebody who hunts it this close",
            () -> hunter.flees,
            to -> hunter.flees = to);
    }

    private void flight(Manners manners) {
        blocks("leg", "It runs this far before it turns", () -> manners.leg, to -> manners.leg = to);
        blocks("safe", "This far from the danger it stops running", () -> manners.safe, to -> manners.safe = to);
        blocks("hears", "Others of its kind this close run along", () -> manners.hears, to -> manners.hears = to);
        blocks("roams", "It walks this far to look around", () -> manners.roams, to -> manners.roams = to);
    }

    private void speeds(Manners manners) {
        speed("walk_speed", "Speed while it walks about", () -> manners.strolls, to -> manners.strolls = to);
        speed("flee_speed", "Speed while it runs away", () -> manners.flees, to -> manners.flees = to);
        if (manners.chases == 0) return;
        speed("chase_speed", "Speed right behind its prey", () -> manners.chases, to -> manners.chases = to);
    }

    private void blocks(String name, String about, DoubleSupplier value, DoubleConsumer change) {
        settings.add(new WorldSetting(prefix + name, about + ", in blocks", value, change).between(0, FURTHEST));
    }

    private void speed(String name, String about, DoubleSupplier value, DoubleConsumer change) {
        settings
            .add(new WorldSetting(prefix + name, about + ", 1 is a normal walk", value, change).between(0.2, FASTEST));
    }
}
