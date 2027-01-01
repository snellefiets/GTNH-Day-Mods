package com.snellefiets.dayblocklabels.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import net.minecraft.world.ChunkPosition;

/** A block that its labels call something. It does not change, a change makes a new one. */
public final class Marked {

    private final List<ChunkPosition> places;
    private final String name;
    private final List<String> labels;
    private final List<String> tags;

    public Marked(List<ChunkPosition> places, String name, List<String> labels, List<String> tags) {
        this.places = copy(places);
        this.name = name;
        this.labels = copy(labels);
        this.tags = copy(tags);
    }

    private static <T> List<T> copy(List<T> list) {
        return Collections.unmodifiableList(new ArrayList<>(list));
    }

    /** One block position, or two for a double chest. */
    public List<ChunkPosition> places() {
        return places;
    }

    /** Empty if it has none. If its labels give it several names, the others are among the {@link #labels()}. */
    public String name() {
        return name;
    }

    public List<String> labels() {
        return labels;
    }

    /** Without the sign in front. */
    public List<String> tags() {
        return tags;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Marked marked && places.equals(marked.places)
            && name.equals(marked.name)
            && labels.equals(marked.labels)
            && tags.equals(marked.tags);
    }

    @Override
    public int hashCode() {
        return Objects.hash(places, name, labels, tags);
    }

    @Override
    public String toString() {
        return "Marked " + places + " '" + name + "' " + labels + " " + tags;
    }
}
