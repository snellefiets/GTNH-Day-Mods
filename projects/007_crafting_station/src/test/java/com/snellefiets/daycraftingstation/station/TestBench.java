package com.snellefiets.daycraftingstation.station;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;

import com.snellefiets.daycraftingstation.DayCraftingStationConfig;
import com.snellefiets.daycraftingstation.storage.ConnectedChests;
import com.snellefiets.daycraftingstation.storage.Offset;
import com.snellefiets.daycraftingstation.storage.StorageMirror;
import com.snellefiets.daycraftingstation.storage.Tab;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.ReflectionHelper;
import tconstruct.tools.logic.CraftingStationLogic;
import tconstruct.util.config.PHConstruct;

/**
 * A station with its chests, once on the server and once on the client. Every click runs on both, then the server
 * compares the replies, exactly like Minecraft. With {@link #slow} everything stays in transit until someone delivers
 * it.
 */
final class TestBench {

    static final int X = 5;
    static final int Y = 5;
    static final int Z = 5;
    static final int INVENTORY = 10;
    static final int LIST = StationContainer.FIRST_STORAGE_SLOT;

    static {
        // Forge asks for every block which mod is currently loading. The real Loader would need the launcher
        ReflectionHelper.setPrivateValue(Loader.class, null, Without.constructor(Loader.class), "instance");
        Bootstrap.func_151354_b();
        PHConstruct.craftingStationBlacklist = new HashSet<>();
        // The blocks that the barrels and the picky chests stand under here
        DayCraftingStationConfig.Storage.always = new String[] { "minecraft:enchanting_table",
            "minecraft:brewing_stand" };
        DayCraftingStationConfig.Storage.never = new String[] { "minecraft:hopper", "minecraft:dispenser",
            "minecraft:dropper" };
        // Like the Creosote Balls: four full buckets, four of something else
        CraftingManager.getInstance()
            .addRecipe(
                new ItemStack(Items.brick, 4),
                "BCB",
                "C C",
                "BCB",
                'B',
                Items.water_bucket,
                'C',
                Items.clay_ball);
    }

    final TestWorld world = TestWorld.create(false);
    final TestPlayer server = TestPlayer.create(world);
    final TestPlayer client;
    private final TestWorld clientWorld = TestWorld.create(true);
    private final CraftingStationLogic real = world.place(X, Y, Z, Blocks.crafting_table, new CraftingStationLogic());
    private final List<TileEntity> containers = new ArrayList<>();
    StationContainer onServer;
    StationContainer onClient;
    ConnectedChests storage;
    /** The client got a different result than the server this often. */
    int disagreements;
    /** Clicks and confirmations that the server has not seen yet. */
    final Deque<Runnable> toServer = new ArrayDeque<>();
    boolean slow;
    /** What recipes other than those with gold have used up and produced. */
    private final Map<String, Integer> crafted = new TreeMap<>();

    TestBench() {
        client = TestPlayer.create(clientWorld);
        server.client = client;
    }

    TileEntityChest chest(int x, int y, int z, ItemStack... contents) {
        TileEntityChest chest = world.place(X + x, Y + y, Z + z, Blocks.chest, new TileEntityChest());
        containers.add(chest);
        for (int i = 0; i < contents.length; i++)
            chest.setInventorySlotContents(i, ItemStack.copyItemStack(contents[i]));
        return chest;
    }

    TestBarrel barrel(int x, int y, int z, int compartments, int capacity) {
        TestBarrel barrel = world
            .place(X + x, Y + y, Z + z, Blocks.enchanting_table, new TestBarrel(compartments, capacity));
        containers.add(barrel);
        return barrel;
    }

    <T extends TileEntity> T container(int x, int y, int z, Block block, T container) {
        containers.add(container);
        return world.place(X + x, Y + y, Z + z, block, container);
    }

    TestBench open() {
        return open(false);
    }

    TestBench open(boolean clickIntoGrid) {
        storage = ConnectedChests.find(world, X, Y, Z, server);
        CraftingStationLogic clientStation = clientWorld
            .place(X, Y, Z, Blocks.crafting_table, new CraftingStationLogic());
        onClient = (StationContainer) new StationStandIn(
            clientStation,
            storage == null ? null : new StorageMirror(storage.layout, Collections.<Tab>emptyList()),
            false,
            clickIntoGrid).getGuiContainer(client.inventory, clientWorld, X, Y, Z);
        client.openContainer = onClient;
        // Minecraft treats the enchanting table like a click: after a disagreement it does not count
        onClient.connect(code -> {
            StationContainer meant = onServer;
            sendToServer(() -> {
                if (meant != onServer || !onServer.isPlayerNotUsingContainer(server)) return;
                onServer.enchantItem(server, code);
                onServer.detectAndSendChanges();
            });
        });
        onServer = (StationContainer) new StationStandIn(real, storage, false, clickIntoGrid)
            .getGuiContainer(server.inventory, world, X, Y, Z);
        server.openContainer = onServer;
        onServer.addCraftingToCrafters(server);
        deliver();
        return this;
    }

    void click(int slot, int mouseButton, int mode) {
        ItemStack fromClient = ItemStack.copyItemStack(onClient.slotClick(slot, mouseButton, mode, client));
        sendToServer(() -> clickOnServer(slot, mouseButton, mode, fromClient));
    }

    private void clickOnServer(int slot, int mouseButton, int mode, ItemStack fromClient) {
        // After a disagreement no click counts until the client confirms
        if (!onServer.isPlayerNotUsingContainer(server)) return;
        ItemStack result = onServer.getSlot(0)
            .getStack();
        boolean other = slot == 0 && result != null && ItemCounter.gold(result) == 0;
        Map<String, Integer> before = other ? takeInventory() : null;
        ItemStack fromServer = onServer.slotClick(slot, mouseButton, mode, server);
        if (other) {
            Map<String, Integer> after = takeInventory();
            if (result.getItem() == Items.brick) checkBucketRecipe(before, after);
            before.forEach((what, amount) -> crafted.merge(what, amount, Integer::sum));
            after.forEach((what, amount) -> crafted.merge(what, -amount, Integer::sum));
        }
        if (ItemStack.areItemStacksEqual(fromClient, fromServer)) {
            server.isChangingQuantityOnly = true;
            onServer.detectAndSendChanges();
            server.isChangingQuantityOnly = false;
        } else {
            disagreements++;
            server.inTransit.add(() -> toServer.add(() -> onServer.setPlayerIsPresent(server, true)));
            onServer.setPlayerIsPresent(server, false);
            server.sendContainerToPlayer(onServer);
        }
    }

    /** Every round turns four full buckets into four empty ones. */
    private static void checkBucketRecipe(Map<String, Integer> before, Map<String, Integer> after) {
        int bricks = change(before, after, Items.brick);
        boolean right = bricks == change(before, after, Items.bucket)
            && bricks == -change(before, after, Items.water_bucket)
            && bricks == -change(before, after, Items.clay_ball);
        if (!right) throw new AssertionError("wrong amounts while crafting: " + before + " became " + after);
    }

    private static int change(Map<String, Integer> before, Map<String, Integer> after, Item item) {
        String name = Stacks.name(new ItemStack(item));
        return after.getOrDefault(name, 0) - before.getOrDefault(name, 0);
    }

    /** A shortcut of Bogosorter: one from this slot into the inventory. It only runs on the server. */
    void takeOne(int slotNumber) {
        sendToServer(() -> {
            Slot slot = onServer.getSlot(slotNumber);
            ItemStack current = slot.getStack();
            if (current == null) return;
            ItemStack one = current.copy();
            one.stackSize = 1;
            if (!server.inventory.addItemStackToInventory(one)) return;
            ItemStack rest = current.copy();
            rest.stackSize--;
            slot.putStack(rest.stackSize == 0 ? null : rest);
        });
    }

    /** Another one: throws the stack away, but only if the slot is empty afterwards. */
    void throwAway(int slotNumber) {
        sendToServer(() -> {
            Slot slot = onServer.getSlot(slotNumber);
            ItemStack current = slot.getStack();
            if (current == null || !slot.canTakeStack(server)) return;
            slot.putStack(null);
            if (slot.getStack() == null) server.thrownAway.add(current);
        });
    }

    private void sendToServer(Runnable action) {
        toServer.add(action);
        if (!slow) deliver();
    }

    void arriveOnServer(int howMany) {
        for (; howMany > 0 && !toServer.isEmpty(); howMany--) toServer.poll()
            .run();
    }

    void arriveOnClient(int howMany) {
        for (; howMany > 0 && !server.inTransit.isEmpty(); howMany--) server.inTransit.poll()
            .run();
        onClient.showNewlyFilled();
    }

    private void deliver() {
        while (!toServer.isEmpty() || !server.inTransit.isEmpty()) {
            arriveOnServer(Integer.MAX_VALUE);
            arriveOnClient(Integer.MAX_VALUE);
        }
    }

    void serverTick() {
        server.ticksExisted++;
        onServer.detectAndSendChanges();
    }

    void tick() {
        serverTick();
        deliver();
    }

    /** A click, and the server has time to answer. */
    void clickAndTick(int slot, int mouseButton, int mode) {
        click(slot, mouseButton, mode);
        tick();
        assertInSync();
    }

    /** The tab of this chest, as seen from the station. */
    int storageAt(int x, int y, int z) {
        for (int number = 0; number < storage.storageCount(); number++) {
            for (Offset position : storage.layout.parts[number].positions) {
                if (position.equals(new Offset(x, y, z))) return number;
            }
        }
        throw new AssertionError("there is no storage: " + x + ", " + y + ", " + z);
    }

    void selectTab(int number) {
        onClient.selectTab(number);
    }

    void selectMainChest(int number) {
        onClient.selectMainChest(number);
    }

    void selectTabAndTick(int number) {
        selectTab(number);
        tick();
        assertInSync();
    }

    /** The button in the window. */
    void putBack() {
        pressButton();
        tick();
        assertInSync();
    }

    void pressButton() {
        sendToServer(onServer::dumpCraftingGrid);
    }

    /** The clear button of Crafting Tweaks: past the slots, everything in one go. It only runs on the server. */
    void clearGrid() {
        sendToServer(() -> {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = onServer.craftMatrix.getStackInSlot(i);
                if (server.inventory.addItemStackToInventory(stack)) {
                    onServer.craftMatrix.setInventorySlotContents(i, null);
                }
            }
            onServer.detectAndSendChanges();
        });
    }

    /** The client only says that it closes the window, everything else happens on the server. */
    void close() {
        onServer.onContainerClosed(server);
    }

    /** Client and server have to show the same, otherwise the player sees things that do not exist. */
    void assertInSync() {
        for (int i = 0; i < onServer.inventorySlots.size(); i++) {
            String expected = text(onServer.getSlot(i));
            String actual = text(onClient.getSlot(i));
            if (!expected.equals(actual))
                throw new AssertionError("slot " + i + ": server " + expected + ", client " + actual);
        }
        String expected = Stacks.text(server.inventory.getItemStack());
        String actual = Stacks.text(client.inventory.getItemStack());
        if (!expected.equals(actual))
            throw new AssertionError("in the hand: server " + expected + ", client " + actual);
        expected = origin(onServer);
        actual = origin(onClient);
        if (!expected.equals(actual)) throw new AssertionError("origin: server " + expected + ", client " + actual);
        expected = onServer.openTab() + " main chest " + onServer.mainChest();
        actual = onClient.openTab() + " main chest " + onClient.mainChest();
        if (!expected.equals(actual)) throw new AssertionError("tab: server " + expected + ", client " + actual);
    }

    /** Shift + click puts back there what came from the chests. */
    private static String origin(StationContainer window) {
        return Integer.toBinaryString(window.logic.getSideInventoryPreferences()) + " hand "
            + window.carriedStackPrefersSideInventory;
    }

    private static String text(Slot slot) {
        return Stacks.text(slot.getStack());
    }

    /** The list as the player sees it. */
    List<String> list() {
        onClient.showNewlyFilled();
        String[] positions = new String[onClient.logic.slotCount];
        for (int i = LIST; i < onClient.inventorySlots.size(); i++) {
            StorageSlot slot = (StorageSlot) onClient.getSlot(i);
            if (slot.isVisible()) positions[slot.getVisualIndex()] = text(slot);
        }
        List<String> list = new ArrayList<>();
        for (String position : positions) list.add(position);
        return list;
    }

    /** The slot at this position of the area. */
    int slotAt(int position) {
        for (int i = LIST; i < onClient.inventorySlots.size(); i++) {
            if (((StorageSlot) onClient.getSlot(i)).getVisualIndex() == position) return i;
        }
        throw new AssertionError("not visible: " + position);
    }

    /** The first slot of the list with this item. */
    int inList(ItemStack what) {
        for (int i = LIST; i < onServer.inventorySlots.size(); i++) {
            ItemStack current = onServer.getSlot(i)
                .getStack();
            if (current != null && Stacks.name(current)
                .equals(Stacks.name(what))) return i;
        }
        throw new AssertionError("not in the list: " + Stacks.text(what));
    }

    void give(int index, ItemStack stack) {
        server.inventory.setInventorySlotContents(index, stack);
        tick();
    }

    /** Everything there is on the server. */
    Map<String, Integer> takeInventory() {
        ItemCounter counter = new ItemCounter();
        for (TileEntity container : containers) {
            if (container instanceof TestBarrel barrel) counter.addBarrel(barrel);
            else counter.addAll((IInventory) container);
        }
        counter.addCraftingGrid(real);
        counter.addAll(server.inventory);
        counter.add(server.inventory.getItemStack());
        server.thrownAway.forEach(counter::add);
        counter.add(crafted);
        return counter.result();
    }
}
