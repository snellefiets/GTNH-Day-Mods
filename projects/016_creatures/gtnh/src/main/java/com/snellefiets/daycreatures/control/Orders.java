package com.snellefiets.daycreatures.control;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.order.Order.Kind;
import com.snellefiets.daycreatures.order.Steerable;
import com.snellefiets.daylib.api.control.Things;
import com.snellefiets.daylib.api.control.WorldCommand;
import com.snellefiets.daylib.api.service.ArgSpec;
import com.snellefiets.daylib.api.service.Args;

/** Everything one can tell a single animal. */
final class Orders {

    static final String GONE = "it is not here any more";
    static final int NAME_LENGTH = 40;

    private static final int LONGEST = 600;

    private Orders() {}

    static List<WorldCommand> all() {
        List<WorldCommand> all = new ArrayList<>(moving());
        all.addAll(quiet());
        all.addAll(aboutOthers());
        all.add(
            new WorldCommand(
                "stop",
                "Forgets what it was told and does what it wants",
                new ArgSpec(),
                (world, thing, args) -> stop(world, thing)).forThings(Kinds.ALL));
        return all;
    }

    private static List<WorldCommand> moving() {
        return Arrays.asList(
            order(
                Kind.GO_TO,
                "Goes to this place on the ground. A bird flies there and sits down somewhere close",
                Kinds.ALL,
                timed().whole(Order.X)
                    .whole(Order.Z)
                    .word(Order.PACE, "walk if missing", "walk", Order.RUN)
                    .optional(Order.PACE)),
            order(
                Kind.FLEE,
                "Runs away until it is far enough. Without from it runs from the closest player. "
                    + "way away: straight away from them. way open: to where there is most room to walk, looked up again "
                    + "every few blocks. Neither of them leaps over anything",
                Kinds.ALL,
                timed().text(Order.FROM, NAME_LENGTH, "a thing")
                    .whole(Order.BLOCKS, 5, 64, "so far from them")
                    .word(Order.WAY, "away if missing", "away", Order.OPEN)
                    .optional(Order.FROM)
                    .optional(Order.BLOCKS)
                    .optional(Order.WAY)),
            order(
                Kind.LEAP,
                "One leap away from somebody, over whatever is in the way: a fence, a ditch, a block. "
                    + "It fails if there is no safe place behind it. Without from it leaps from the closest player",
                Kinds.GROUND,
                new ArgSpec().text(Order.FROM, NAME_LENGTH, "a thing")
                    .whole(Order.BLOCKS, 2, 8, "at most so far")
                    .optional(Order.FROM)
                    .optional(Order.BLOCKS)));
    }

    private static List<WorldCommand> quiet() {
        return Arrays.asList(
            order(
                Kind.STAY_NEAR,
                "Stays around this place, walks about and grazes there",
                Kinds.GROUND,
                timed().whole(Order.X)
                    .whole(Order.Z)
                    .whole(Order.BLOCKS, 2, 32, "at most so far from there")
                    .optional(Order.BLOCKS)),
            order(Kind.REST, "Lies down, whoever comes", Kinds.GROUND, timed()),
            order(Kind.EAT, "Lowers its head and grazes", Kinds.GROUND, timed()));
    }

    private static List<WorldCommand> aboutOthers() {
        return Arrays.asList(
            order(
                Kind.FOLLOW,
                "Walks behind somebody, whoever it is",
                Kinds.GROUND,
                timed().text(Order.WHOM, NAME_LENGTH, "a thing")
                    .whole(Order.BLOCKS, 1, 32, "keeps this distance")
                    .optional(Order.BLOCKS)),
            order(
                Kind.LOOK_AT,
                "Sits up and looks at somebody",
                Kinds.GROUND,
                timed().text(Order.WHOM, NAME_LENGTH, "a thing")),
            order(
                Kind.HUNT,
                "Stalks and chases this animal, hungry or not",
                Collections.singletonList("fox"),
                new ArgSpec().text(Order.WHOM, NAME_LENGTH, "a mouse, hare, squirrel or hedgehog on the ground")));
    }

    private static ArgSpec timed() {
        return new ArgSpec().whole(Order.SECONDS, 1, LONGEST, "at most so long")
            .optional(Order.SECONDS);
    }

    private static WorldCommand order(Kind kind, String about, List<String> kinds, ArgSpec args) {
        return new WorldCommand(kind.command(), about, args, (world, thing, values) -> give(kind, world, thing, values))
            .forThings(kinds);
    }

    private static String give(Kind kind, World world, String thing, Args args) {
        Entity animal = Things.find(world, thing);
        if (!(animal instanceof Steerable)) return GONE;
        try {
            ((Steerable) animal).follow(new Order(kind, args, world));
            return null;
        } catch (IllegalArgumentException error) {
            return error.getMessage();
        }
    }

    private static String stop(World world, String thing) {
        Entity animal = Things.find(world, thing);
        if (!(animal instanceof Steerable)) return GONE;
        ((Steerable) animal).stop();
        return null;
    }
}
