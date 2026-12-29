package com.snellefiets.daylib.api.control;

import java.util.Collections;
import java.util.List;

import net.minecraft.world.World;

import com.snellefiets.daylib.api.service.ArgSpec;
import com.snellefiets.daylib.api.service.Args;

/** Something one can tell a part of the world to do. */
public final class WorldCommand {

    public interface Start {

        /**
         * @param thing who shall do it, {@code null} for a command without a thing
         * @return why it is not possible, {@code null} if it has begun
         */
        String start(World world, String thing, Args args);
    }

    public final String name;
    /** What happens then. */
    public final String about;
    /** Who can do that, empty for a command without a thing. */
    public final List<String> kinds;
    public final ArgSpec args;
    public final Start start;

    private WorldCommand(String name, String about, List<String> kinds, ArgSpec args, Start start) {
        this.name = name;
        this.about = about;
        this.kinds = kinds;
        this.args = args;
        this.start = start;
    }

    /** @param kinds as in {@link Sight#kind} */
    public static WorldCommand forThings(String name, String about, List<String> kinds, ArgSpec args, Start start) {
        return new WorldCommand(name, about, kinds, args, start);
    }

    public static WorldCommand general(String name, String about, ArgSpec args, Start start) {
        return new WorldCommand(name, about, Collections.emptyList(), args, start);
    }

    public boolean isFor(String kind) {
        return kinds.contains(kind);
    }
}
