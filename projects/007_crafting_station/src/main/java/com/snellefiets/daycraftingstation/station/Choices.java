package com.snellefiets.daycraftingstation.station;

import java.util.function.IntConsumer;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.storage.Choice;
import com.snellefiets.daycraftingstation.storage.CombinedStorage;

/** What the player has chosen in this window, on server and client. The client reports every choice as a number. */
final class Choices {

    /** The number for the main chest is higher by this much than the one for the tab. There are at most 26 chests. */
    private static final int CODES_PER_CHOICE = 32;

    /** Per {@link Choice} the number of the storage or {@link CombinedStorage#NONE}. */
    private final int[] chosen;
    /** Only on the client: the way to the server. */
    @Nullable
    private IntConsumer toServer;

    Choices(int openTab, int mainChest) {
        chosen = new int[] { openTab, mainChest };
    }

    int get(Choice choice) {
        return chosen[choice.ordinal()];
    }

    void connect(IntConsumer sender) {
        toServer = sender;
    }

    /** Only on the client. */
    void choose(Choice choice, int number) {
        chosen[choice.ordinal()] = number;
        report(choice);
    }

    private void report(Choice choice) {
        if (toServer != null) toServer.accept(choice.ordinal() * CODES_PER_CHOICE + toSend(choice));
    }

    /** 0 = none, because a negative number does not survive the trip. */
    int toSend(Choice choice) {
        return get(choice) + 1;
    }

    /** On the server, for what {@link #report} has sent. null = there is no such choice or storage. */
    @Nullable
    Choice accept(int code, int storageCount) {
        if (code < 0 || code >= chosen.length * CODES_PER_CHOICE) return null;
        int number = code % CODES_PER_CHOICE - 1;
        if (number >= storageCount) return null;
        Choice choice = Choice.values()[code / CODES_PER_CHOICE];
        chosen[choice.ordinal()] = number;
        return choice;
    }

    /**
     * If the two disagreed, the server has discarded everything until the client confirmed it, including a switch. Then
     * the client says it again, because what the player sees is what counts.
     */
    void reportAgainIfDifferent(Choice choice, int onServer) {
        if (onServer != toSend(choice)) report(choice);
    }
}
