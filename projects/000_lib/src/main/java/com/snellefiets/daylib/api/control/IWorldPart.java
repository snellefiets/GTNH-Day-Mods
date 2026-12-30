package com.snellefiets.daylib.api.control;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.world.World;

/**
 * A part of the world that others may watch and steer, for example all animals of a mod. Whoever steers may be another
 * mod or an AI that only knows what is written here, so every text explains itself, in short English sentences.
 *
 * Only called on the server, in its tick.
 */
public interface IWorldPart {

    /** What this is and how it lives when nobody steers it. */
    String about();

    /** Everything there is right now. Asked several times a second while somebody watches. */
    void show(World world, Consumer<Sight> into);

    /** What it reports with {@link WorldControl#tell}, and what each of these words means. */
    Map<String, String> events();

    List<WorldCommand> commands();

    /** What can be asked about this part, none unless it says otherwise. */
    default List<WorldQuestion> questions() {
        return Collections.emptyList();
    }

    /** Always the same ones: each remembers how it was in the beginning. */
    List<WorldSetting> settings();

    /** Nobody steers any more. From now on everything does what it wants again. */
    void release();
}
