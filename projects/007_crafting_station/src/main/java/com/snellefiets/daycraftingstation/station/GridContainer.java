package com.snellefiets.daycraftingstation.station;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import tconstruct.tools.inventory.CraftingStationContainer;
import tconstruct.tools.logic.CraftingStationLogic;

/**
 * Lets full buckets pile up in the crafting grid and makes sure that no pile ever leaves it. Tinkers calculates the
 * clicks, it already knows slots with a limit of their own.
 */
abstract class GridContainer extends CraftingStationContainer {

    /** The first one is the result, after that come the grid and the inventory. */
    static final int RESULT = 0;
    static final int FIRST_GRID_SLOT = 1;
    static final int GRID_SIZE = 9;
    static final int FIRST_INVENTORY_SLOT = FIRST_GRID_SLOT + GRID_SIZE;
    static final int INVENTORY_SIZE = 36;

    protected final EntityPlayer player;
    /** What lies on top of the one bucket that the current recipe uses up. */
    private final ItemStack[] setAside = new ItemStack[GRID_SIZE];
    private boolean dumping;

    GridContainer(InventoryPlayer playerInventory, CraftingStationLogic station, int x, int y, int z) {
        super(playerInventory, station, x, y, z);
        player = playerInventory.player;
    }

    /** Already runs while Tinkers builds the window. */
    @Override
    protected Slot addSlotToContainer(Slot slot) {
        return super.addSlotToContainer(slot.inventory == craftMatrix ? new GridSlot(craftMatrix, slot) : slot);
    }

    static boolean isInInventory(int slotNumber) {
        return slotNumber >= FIRST_INVENTORY_SLOT && slotNumber < FIRST_INVENTORY_SLOT + INVENTORY_SIZE;
    }

    /** Only for piles, because in such a slot Tinkers cannot swap the contents with what the player holds. */
    @Override
    public boolean isExtendedStackSlot(int slot) {
        return isCraftingGridSlot(slot) ? ((GridSlot) getSlot(slot)).isPileWith(player.inventory.getItemStack())
            : super.isExtendedStackSlot(slot);
    }

    // Crafting ----------------------------------------------------------------------------------

    @Override
    public void dumpCraftingGrid() {
        dumping = true;
        try {
            super.dumpCraftingGrid();
        } finally {
            dumping = false;
        }
    }

    /**
     * Runs right before the ingredients are used up. With a single bucket in the slot, Minecraft and all other mods
     * calculate as always.
     */
    @Override
    public void beginBatchCraftingUpdate() {
        super.beginBatchCraftingUpdate();
        if (dumping) return;
        for (int i = 0; i < GRID_SIZE; i++) {
            ItemStack stack = craftMatrix.getStackInSlot(i);
            setAside[i] = LiquidContainers.isPile(stack) ? LiquidContainers.takeAllButOne(stack) : null;
        }
    }

    @Override
    public void endBatchCraftingUpdate() {
        for (int i = 0; i < GRID_SIZE; i++) {
            if (setAside[i] != null) putBackOnGrid(i, setAside[i]);
            setAside[i] = null;
        }
        super.endBatchCraftingUpdate();
    }

    /** If the inventory is full, Minecraft leaves the empty bucket in the slot. */
    private void putBackOnGrid(int index, ItemStack rest) {
        ItemStack left = craftMatrix.getStackInSlot(index);
        boolean notUsedUp = stacksCanMerge(left, rest);
        if (notUsedUp) rest.stackSize += left.stackSize;
        craftMatrix.setInventorySlotContents(index, rest);
        if (left != null && !notUsedUp) handOut(left, Target.INVENTORY);
    }

    /** Shift + click. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer clicker, int slotNumber) {
        if (slotNumber != RESULT) return super.transferStackInSlot(clicker, slotNumber);
        ItemStack result = getSlot(RESULT).getStack();
        ItemStack taken = super.transferStackInSlot(clicker, RESULT);
        // If only a part fits into the inventory, the rest would be lost, at the crafting table too
        if (taken != null && result.stackSize > 0) clicker.dropPlayerItemWithRandomChoice(result.copy(), false);
        return taken;
    }

    // Out of the grid ---------------------------------------------------------------------------

    private enum Target {
        INVENTORY,
        CHESTS
    }

    /** One per slot. The other target comes second, and what fits nowhere drops at the player's feet. */
    private void handOut(ItemStack stack, Target first) {
        boolean chestsInReach = CraftingStationLogic.isUseableByPlayer(player, inventories);
        if (first == Target.CHESTS && chestsInReach) moveToChest(stack);
        moveToPlayerInventory(stack);
        if (chestsInReach) moveToChest(stack);
        while (stack.stackSize > 0) player.dropPlayerItemWithRandomChoice(stack.splitStack(1), false);
    }

    /** The dead have already lost their inventory, for them the piles stay in the station. */
    @Override
    public void onContainerClosed(EntityPlayer closer) {
        super.onContainerClosed(closer);
        if (closer.worldObj.isRemote || !closer.isEntityAlive()) return;
        for (int i = 0; i < GRID_SIZE; i++) {
            ItemStack stack = craftMatrix.getStackInSlot(i);
            if (!LiquidContainers.isPile(stack)) continue;
            boolean cameFromChest = logic.prefersSideInventory(FIRST_GRID_SLOT + i);
            handOut(
                craftMatrix.decrStackSize(i, stack.stackSize - 1),
                cameFromChest ? Target.CHESTS : Target.INVENTORY);
        }
    }

    /**
     * Some mods reach past the slots: the clear button of Crafting Tweaks hands a whole pile to the inventory. It ends
     * with this method, so nobody gets to see or use that pile.
     */
    @Override
    public void detectAndSendChanges() {
        if (!player.worldObj.isRemote) breakUpPilesOfPlayer();
        super.detectAndSendChanges();
    }

    private void breakUpPilesOfPlayer() {
        for (int i = FIRST_INVENTORY_SLOT; i < FIRST_INVENTORY_SLOT + INVENTORY_SIZE; i++) {
            breakUp(getSlot(i).getStack());
        }
        breakUp(player.inventory.getItemStack());
    }

    private void breakUp(ItemStack stack) {
        if (LiquidContainers.isPile(stack)) handOut(LiquidContainers.takeAllButOne(stack), Target.INVENTORY);
    }
}
