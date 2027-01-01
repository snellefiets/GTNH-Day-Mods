package com.snellefiets.dayblocklabels.label;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

/** A label: which side, where on it, which items and what it looks like. */
public final class Label {

    public static final int POSITIONS = 9;
    public static final int SIZES = 3;
    /** Quarter turns until it is the same again. */
    public static final int ROTATIONS = 4;
    public static final int WOOD_TYPES = 6;

    /** The labeled side of the block behind it, 0 to 5. */
    public final int side;
    /** On the top and bottom of the block: where the player looked when attaching it. */
    public final int facing;
    private final List<ItemStack> items = new ArrayList<>(LabelLayout.MAX_ITEMS);
    private int position;
    private int size = LabelLayout.MEDIUM;
    private int rotation;
    private int wood;
    private Inscription inscription = new Inscription();

    public Label(int side, int position, int facing) {
        this.side = side;
        this.position = position;
        this.facing = side < 2 ? facing : 0;
    }

    /** 0 to 8, row by row from the top left to the bottom right. */
    public int position() {
        return position;
    }

    /** 0 to 2 for S, M and L. */
    public int size() {
        return size;
    }

    /** Quarter turns clockwise. */
    public int rotation() {
        return rotation;
    }

    /** Like Minecraft's planks: Oak, Spruce, Birch, Jungle, Acacia, Dark Oak. */
    public int wood() {
        return wood;
    }

    public Inscription inscription() {
        return inscription;
    }

    /** Does it carry a name, a label or a tag? */
    public boolean isInscribed() {
        return !inscription.isEmpty();
    }

    /** No gaps and never {@code null} in it. Empty as long as there is only the line. */
    public List<ItemStack> items() {
        return items;
    }

    /** @return {@code null} if there is none */
    public ItemStack item(int slot) {
        return slot >= 0 && slot < items.size() ? items.get(slot) : null;
    }

    void setPosition(int value) {
        position = value;
    }

    void setSize(int value) {
        size = value;
    }

    void setRotation(int value) {
        rotation = value;
    }

    void setWood(int value) {
        wood = value;
    }

    void setInscription(Inscription value) {
        inscription = value;
    }

    /**
     * No gap remains behind the last item, and the ones after it move up.
     *
     * @param stack {@code null} removes the item
     */
    void setItem(int slot, ItemStack stack) {
        boolean isTaken = slot < items.size();
        if (stack == null) {
            if (isTaken) items.remove(slot);
        } else if (isTaken) {
            items.set(slot, ItemPicture.of(stack));
        } else {
            items.add(ItemPicture.of(stack));
        }
    }

    public LabelLayout layout(BlockFace face) {
        return new LabelLayout(face.width, face.height, new Arrangement(position, items.size(), size, rotation));
    }
}
