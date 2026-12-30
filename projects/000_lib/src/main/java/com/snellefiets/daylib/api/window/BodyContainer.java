package com.snellefiets.daylib.api.window;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * A window with the slots of a player, who does not have to be the one who looks at it. Both sides add the same slots,
 * see {@link BodyInventory#slots}.
 *
 * Never pass body slots as the target to {@code mergeItemStack}: in this version of Minecraft it does not ask whether
 * an
 * item fits. To move something there, ask {@code isItemValid} and {@code getSlotStackLimit} of the slot yourself.
 */
public abstract class BodyContainer extends Container {

    private final Map<BodyPart, BodySlot[]> parts = new EnumMap<>(BodyPart.class);

    /**
     * Adds one slot for each slot of the player that the window has room for.
     *
     * @param grids where each part is, {@code BodyPart::grid} for the usual places
     */
    protected final void addBodySlots(BodyInventory body, Function<BodyPart, SlotGrid> grids) {
        BodyCell[] cells = BodyLayout.arrange(body.slots());
        for (int i = 0; i < cells.length; i++) {
            BodyCell cell = cells[i];
            if (cell == null) continue;
            BodySlot slot = new BodySlot(body, i, cell, grids.apply(cell.part));
            addSlotToContainer(slot);
            parts.computeIfAbsent(cell.part, part -> new BodySlot[part.size()])[cell.index] = slot;
        }
    }

    /** @return {@code null} if the player does not have this slot */
    @Nullable
    public final BodySlot bodySlot(BodyPart part, int index) {
        BodySlot[] slots = parts.get(part);
        return slots == null ? null : slots[index];
    }

    /** Whether the player has any slot of this part. */
    public final boolean has(BodyPart part) {
        return parts.containsKey(part);
    }

    /**
     * The side that shows the window cannot tell what fits, and if it was wrong Minecraft does not always correct it.
     * So
     * the whole window is sent again after every click.
     */
    @Override
    public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
        ItemStack result = super.slotClick(slot, button, mode, player);
        if (player instanceof EntityPlayerMP viewer) viewer.sendContainerToPlayer(this);
        return result;
    }

    /** Shift-click moves nothing until a window says otherwise. The method of Minecraft would never come to an end. */
    @Nullable
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return null;
    }
}
