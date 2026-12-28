package com.snellefiets.dayoutfitchest.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** A slot to look at. Nothing goes in and nothing comes out. */
public final class DisplaySlot extends Slot {

    private final DisplayInventory display;
    private final Section section;

    DisplaySlot(DisplayInventory display, Section section, int index) {
        super(
            display,
            section.cell(index),
            section.x + index % section.columns * Section.SLOT_SIZE,
            section.y + index / section.columns * Section.SLOT_SIZE);
        this.display = display;
        this.section = section;
    }

    /** Empty extras stay away, there are a lot of them. The knapsack is either there or not. */
    public boolean isVisible() {
        return switch (section) {
            case EXTRAS -> getHasStack();
            case KNAPSACK -> display.isUsed(section);
            default -> true;
        };
    }

    /** Whether it lights up under the mouse. */
    @Override
    public boolean func_111238_b() {
        return isVisible();
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        return false;
    }
}
