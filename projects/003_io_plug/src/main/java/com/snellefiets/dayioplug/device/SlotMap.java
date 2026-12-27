package com.snellefiets.dayioplug.device;

import java.util.Arrays;
import java.util.BitSet;
import java.util.Objects;
import java.util.function.IntFunction;

/**
 * Which slots of a device are input, which are output? Pure calculation, without the game. The numbers in the window
 * count through these lists from 1, the slots themselves count from 0 as in the device.
 */
public final class SlotMap {

    private final int[] input;
    private final int[] output;

    private SlotMap(BitSet input, BitSet output) {
        this.input = input.stream()
            .toArray();
        this.output = output.stream()
            .toArray();
    }

    /** For machines that name their inputs and outputs themselves. */
    static SlotMap fixed(int firstInput, int inputs, int firstOutput, int outputs) {
        BitSet input = new BitSet();
        input.set(firstInput, firstInput + inputs);
        BitSet output = new BitSet();
        output.set(firstOutput, firstOutput + outputs);
        return new SlotMap(input, output);
    }

    /**
     * Input is what accepts something. Output is what gives something out and accepts nothing, otherwise a plug would
     * take the raw material out again. If there is no such slot, as in a chest, everything that gives something out is
     * output.
     *
     * @param reachable         the device makes these accessible on any side
     * @param dependsOnContents this device only gives out what really is in the slot. An empty slot then says no to
     *                          every question, but can still be an output.
     */
    static SlotMap classify(BitSet reachable, BitSet insertable, BitSet extractable, boolean dependsOnContents) {
        BitSet output = without(extractable, insertable);
        // As long as nothing has ever come out, the silent slots are the only ones that can be an output
        if (dependsOnContents || extractable.isEmpty() && !insertable.isEmpty())
            output.or(silent(reachable, insertable, extractable));
        if (output.isEmpty()) output = dependsOnContents ? reachable : extractable;
        return new SlotMap(insertable, output);
    }

    /** Slots that neither accept anything nor give anything out. */
    static BitSet silent(BitSet reachable, BitSet insertable, BitSet extractable) {
        return without(without(reachable, insertable), extractable);
    }

    private static BitSet without(BitSet slots, BitSet removed) {
        BitSet rest = (BitSet) slots.clone();
        rest.andNot(removed);
        return rest;
    }

    /**
     * Are all slots the same, as in a chest? Then a single plug may serve all of them at once.
     *
     * @param acceptedItems stands for what a slot accepts. null = cannot be told, that does not count against it
     */
    boolean isStorage(IntFunction<Object> acceptedItems) {
        return input.length > 1 && Arrays.equals(input, output)
            && Arrays.stream(input)
                .mapToObj(acceptedItems)
                .filter(Objects::nonNull)
                .distinct()
                .count() <= 1;
    }

    public int count(boolean output) {
        return list(output).length;
    }

    /** The slot for a number, -1 = it does not exist here. */
    public int slot(boolean output, int number) {
        int[] list = list(output);
        return number < 1 || number > list.length ? -1 : list[number - 1];
    }

    /** The number for a slot, 0 = cannot be chosen. */
    public int number(boolean output, int slot) {
        int[] list = list(output);
        for (int i = 0; i < list.length; i++) {
            if (list[i] == slot) return i + 1;
        }
        return 0;
    }

    private int[] list(boolean wantOutput) {
        return wantOutput ? output : input;
    }
}
