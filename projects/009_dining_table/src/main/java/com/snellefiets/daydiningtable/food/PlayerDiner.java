package com.snellefiets.daydiningtable.food;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.ForgeEventFactory;

import org.jetbrains.annotations.Nullable;

/** A real player at the table. They eat the same way as from the hand, that is why all food mods count it. */
public final class PlayerDiner implements Diner {

    private final EntityPlayer player;

    public PlayerDiner(EntityPlayer player) {
        this.player = player;
    }

    @Override
    public long time() {
        return player.worldObj.getTotalWorldTime();
    }

    /** Not canEat: it also says no while you are still invulnerable after dying. */
    @Override
    public boolean isHungry() {
        return player.getFoodStats()
            .needFood();
    }

    @Override
    public int hunger() {
        return player.getFoodStats()
            .getFoodLevel();
    }

    @Override
    public List<Dish> menu(IInventory table) {
        return Menu.of(table, player);
    }

    /** Spice of Life makes weakened food slower here, and every mod may forbid it. */
    @Override
    public int startBite(ItemStack bite) {
        return ForeignFood
            .ask(bite, 0, () -> ForgeEventFactory.onItemUseStart(player, bite, bite.getMaxItemUseDuration()));
    }

    /** With the volume and pitch that Minecraft uses when eating from the hand. */
    @Override
    public void playChewingSound(ItemStack bite) {
        Random random = player.getRNG();
        if (bite.getItemUseAction() == EnumAction.drink) {
            player.worldObj.playSoundAtEntity(player, "random.drink", 0.5F, random.nextFloat() * 0.1F + 0.9F);
        } else {
            player.worldObj.playSoundAtEntity(
                player,
                "random.eat",
                0.5F + 0.5F * random.nextInt(2),
                (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }
    }

    @Nullable
    @Override
    public ItemStack swallow(ItemStack bite) {
        BiteInHand hand = new BiteInHand(player.inventory, bite);
        try {
            return ForeignFood.ask(bite, null, () -> hand.leftover(finishEating(bite)));
        } finally {
            if (hasDroppedInventory()) {
                drop(hand.heldBefore);
            } else {
                hand.putBack();
            }
        }
    }

    /** The same steps as in EntityPlayer.onItemUseFinish. */
    private ItemStack finishEating(ItemStack bite) {
        ItemStack leftover = bite.onFoodEaten(player.worldObj, player);
        return ForgeEventFactory.onItemUseFinish(player, bite, 0, leftover);
    }

    /** Some food kills. Whatever returns to the inventory after that would be lost. */
    private boolean hasDroppedInventory() {
        return !player.isEntityAlive() && !player.worldObj.getGameRules()
            .getGameRuleBooleanValue("keepInventory");
    }

    private void drop(@Nullable ItemStack stack) {
        if (stack != null) player.dropPlayerItemWithRandomChoice(stack, false);
    }

    @Override
    public void takeLeftover(ItemStack leftover) {
        if (!player.inventory.addItemStackToInventory(leftover)) drop(leftover);
    }
}
