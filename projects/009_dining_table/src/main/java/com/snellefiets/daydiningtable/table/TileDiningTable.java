package com.snellefiets.daydiningtable.table;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.Constants;

import org.apache.commons.lang3.EnumUtils;

import com.snellefiets.daydiningtable.DayDiningTable;
import com.snellefiets.daydiningtable.DayDiningTableBlocks;
import com.snellefiets.daydiningtable.food.EatingHabits;
import com.snellefiets.daydiningtable.food.Menu;

/**
 * The chest in the dining table: 27 slots, for food only. Eating happens in the open window, the table itself does
 * nothing.
 */
public class TileDiningTable extends TileEntity implements IInventory {

    public static final int SLOTS = 27;
    public static final String NAME = "tile." + DayDiningTable.MOD_ID
        + "."
        + DayDiningTableBlocks.DINING_TABLE
        + ".name";

    // These names are part of every saved world
    private static final String NBT_ITEMS = "Items";
    private static final String NBT_SLOT = "Slot";
    private static final String NBT_ROTATION = "Rotation";
    private static final String NBT_RANKING = "Ranking";

    private static final double REACH_SQUARED = 64;
    private static final int PICKUP_DELAY_TICKS = 10;
    /** Contents that fall out keep this distance from the edge of the block. */
    private static final double EDGE = 0.1;

    private final ItemStack[] contents = new ItemStack[SLOTS];
    private EatingHabits habits = EatingHabits.DEFAULT;

    /** It has nothing to do per tick. */
    @Override
    public boolean canUpdate() {
        return false;
    }

    public EatingHabits habits() {
        return habits;
    }

    public void setHabits(EatingHabits newHabits) {
        habits = newHabits;
        markDirty();
    }

    // region Contents

    @Override
    public int getSizeInventory() {
        return SLOTS;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return contents[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack there = contents[slot];
        if (there == null) return null;
        ItemStack taken = there.splitStack(Math.min(count, there.stackSize));
        if (there.stackSize == 0) contents[slot] = null;
        markDirty();
        return taken;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        contents[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) stack.stackSize = getInventoryStackLimit();
        markDirty();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return Menu.isFood(stack);
    }

    /** The table is being broken, everything falls out. */
    void dropContents() {
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = contents[slot];
            contents[slot] = null;
            if (stack == null) continue;
            EntityItem item = new EntityItem(
                worldObj,
                xCoord + randomOffset(),
                yCoord + randomOffset(),
                zCoord + randomOffset(),
                stack);
            item.delayBeforeCanPickup = PICKUP_DELAY_TICKS;
            worldObj.spawnEntityInWorld(item);
        }
    }

    private double randomOffset() {
        return EDGE + (1 - 2 * EDGE) * worldObj.rand.nextFloat();
    }

    // endregion

    // region Window

    @Override
    public String getInventoryName() {
        return NAME;
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5) <= REACH_SQUARED;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    // endregion

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        NBTTagList list = nbt.getTagList(NBT_ITEMS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            int slot = entry.getByte(NBT_SLOT);
            if (slot >= 0 && slot < SLOTS) contents[slot] = ItemStack.loadItemStackFromNBT(entry);
        }
        habits = new EatingHabits(
            saved(nbt, NBT_ROTATION, EatingHabits.DEFAULT.rotation),
            saved(nbt, NBT_RANKING, EatingHabits.DEFAULT.ranking));
    }

    /** An older table has saved nothing, then its name is empty. */
    private static <E extends Enum<E>> E saved(NBTTagCompound nbt, String key, E otherwise) {
        E choice = EnumUtils.getEnum(otherwise.getDeclaringClass(), nbt.getString(key));
        return choice == null ? otherwise : choice;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < SLOTS; slot++) {
            if (contents[slot] == null) continue;
            NBTTagCompound entry = new NBTTagCompound();
            entry.setByte(NBT_SLOT, (byte) slot);
            contents[slot].writeToNBT(entry);
            list.appendTag(entry);
        }
        nbt.setTag(NBT_ITEMS, list);
        nbt.setString(NBT_ROTATION, habits.rotation.name());
        nbt.setString(NBT_RANKING, habits.ranking.name());
    }
}
