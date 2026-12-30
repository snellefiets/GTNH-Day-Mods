package com.snellefiets.daylib.api.control;

import java.util.Collections;
import java.util.List;

import net.minecraft.world.World;

import com.snellefiets.daylib.api.service.ArgSpec;
import com.snellefiets.daylib.api.service.Args;

/**
 * Something one can ask a part of the world. Asking changes nothing in the world.
 *
 * Whoever asks checks the values with {@link #args}, starts the question and then calls {@link Answer#work} once per
 * tick until something comes back. It also gives up after a while, an answer may never come.
 */
public final class WorldQuestion {

    public interface Start {

        /**
         * @param thing whom the question is for, {@code null} for a question without a thing
         * @return never {@code null}, {@link Answer#none} if there can be no answer
         */
        Answer start(World world, String thing, Args args);
    }

    /** The answer while it is being found. A long search takes a part of it in each tick. */
    public interface Answer {

        /**
         * Only called on the server, in its tick. If it takes several ticks, look again each time whether whoever is
         * asked is still there.
         *
         * @return {@code null} as long as it is not ready, a {@link NoAnswer} if there will be none, otherwise the
         *         answer: a map, list, text, number or boolean, made of these only
         */
        Object work();

        /** For {@link Start#start}, if it is clear at once that there is nothing to say. */
        static Answer none(String reason) {
            NoAnswer no = new NoAnswer(reason);
            return () -> no;
        }
    }

    /** Why there is no answer. */
    public static final class NoAnswer {

        /** A short English sentence. */
        public final String reason;

        public NoAnswer(String reason) {
            this.reason = reason;
        }

        @Override
        public String toString() {
            return reason;
        }
    }

    public final String name;
    /** What the answer tells. */
    public final String about;
    /** Who can be asked, empty for a question without a thing. */
    public final List<String> kinds;
    public final ArgSpec args;
    public final Start start;

    /** A question without a thing. */
    public WorldQuestion(String name, String about, ArgSpec args, Start start) {
        this.name = name;
        this.about = about;
        this.args = args;
        this.start = start;
        kinds = Collections.emptyList();
    }

    private WorldQuestion(WorldQuestion same, List<String> kinds) {
        name = same.name;
        about = same.about;
        args = same.args;
        start = same.start;
        this.kinds = kinds;
    }

    /**
     * The same question, but somebody has to be asked.
     *
     * @param who as in {@link Sight#kind}
     */
    public WorldQuestion forThings(List<String> who) {
        return new WorldQuestion(this, who);
    }

    public boolean isFor(String kind) {
        return kinds.contains(kind);
    }
}
