package com.snellefiets.daycraftingstation.station;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.stats.StatBase;
import net.minecraft.world.World;

/** A player. What the server sends arrives in the window of the other one, but only when the test bench delivers it. */
final class TestPlayer extends EntityPlayerMP {

    /** Only for the player on the server: the same player on the client. */
    TestPlayer client;
    List<ItemStack> thrownAway;
    /** What the server has sent and has not arrived yet. */
    Deque<Runnable> inTransit;
    int fullResends;

    private TestPlayer() {
        super(null, null, null, (ItemInWorldManager) null);
    }

    static TestPlayer create(World world) {
        TestPlayer player = Without.constructor(TestPlayer.class);
        player.worldObj = world;
        player.inventory = new InventoryPlayer(player);
        player.capabilities = new PlayerCapabilities();
        player.thrownAway = new ArrayList<>();
        player.inTransit = new ArrayDeque<>();
        player.posX = TestBench.X;
        player.posY = TestBench.Y;
        player.posZ = TestBench.Z + 2;
        return player;
    }

    @Override
    public void sendContainerAndContentsToPlayer(Container container, List<ItemStack> contents) {
        fullResends++;
        ItemStack[] copies = new ItemStack[contents.size()];
        for (int i = 0; i < copies.length; i++) copies[i] = ItemStack.copyItemStack(contents.get(i));
        ItemStack hand = ItemStack.copyItemStack(inventory.getItemStack());
        inTransit.add(() -> {
            client.openContainer.putStacksInSlots(copies);
            client.inventory.setItemStack(hand);
        });
    }

    @Override
    public void sendSlotContents(Container container, int slot, ItemStack contents) {
        if (container.getSlot(slot) instanceof SlotCrafting || isChangingQuantityOnly) return;
        ItemStack copy = ItemStack.copyItemStack(contents);
        inTransit.add(() -> client.openContainer.putStackInSlot(slot, copy));
    }

    @Override
    public void sendProgressBarUpdate(Container container, int number, int value) {
        inTransit.add(() -> client.openContainer.updateProgressBar(number, value));
    }

    @Override
    public EntityItem dropPlayerItemWithRandomChoice(ItemStack stack, boolean far) {
        thrownAway.add(stack);
        return null;
    }

    @Override
    public boolean isEntityAlive() {
        return true;
    }

    @Override
    public void addStat(StatBase value, int amount) {}
}
