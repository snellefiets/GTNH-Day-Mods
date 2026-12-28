package com.snellefiets.daylib.glass;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

import net.minecraft.world.World;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.api.IInspector;
import com.snellefiets.daylib.api.Inspection;

/**
 * All mods that explain blocks. Every question to one of them goes through here, so none of them can crash the game.
 */
public final class Inspectors {

    private static final Inspectors REGISTERED = new Inspectors();

    /** Sorted, so that client and server have the same order. */
    private final Map<String, List<IInspector>> byMod = new TreeMap<>();
    private final Set<String> failed = new HashSet<>();

    Inspectors() {}

    public static Inspectors registered() {
        return REGISTERED;
    }

    public static void add(String modId, IInspector inspector) {
        REGISTERED.put(modId, inspector);
    }

    void put(String modId, IInspector inspector) {
        byMod.computeIfAbsent(modId, key -> new ArrayList<>())
            .add(inspector);
    }

    public boolean isEmpty() {
        return byMod.isEmpty();
    }

    /** Language keys of everything the glass is good for. */
    List<String> topics() {
        return askAll(IInspector::topic);
    }

    public boolean knows(World world, int x, int y, int z) {
        return !askAll(inspector -> inspector.knows(world, x, y, z) ? inspector : null).isEmpty();
    }

    /** Only on the server. */
    public List<Inspection> inspect(World world, int x, int y, int z) {
        return askAll(inspector -> inspector.knows(world, x, y, z) ? inspector.inspect(world, x, y, z) : null);
    }

    /** @return all answers except {@code null} */
    private <T> List<T> askAll(Function<IInspector, T> question) {
        List<T> answers = new ArrayList<>();
        for (Map.Entry<String, List<IInspector>> mod : byMod.entrySet()) {
            for (IInspector inspector : mod.getValue()) {
                T answer = ask(mod.getKey(), inspector, question);
                if (answer != null) answers.add(answer);
            }
        }
        return answers;
    }

    private <T> T ask(String modId, IInspector inspector, Function<IInspector, T> question) {
        try {
            return question.apply(inspector);
        } catch (RuntimeException | LinkageError e) {
            if (isFirstFailure(modId)) DayLib.LOG.error("The Inspection Glass leaves out {}, it failed", modId, e);
            return null;
        }
    }

    /** In single player, client and server ask at the same time. */
    private synchronized boolean isFirstFailure(String modId) {
        return failed.add(modId);
    }
}
