package com.snellefiets.daycraftingstation.storage;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.DayCraftingStationConfig;

import tconstruct.tools.logic.CraftingStationLogic;
import tconstruct.tools.logic.PatternChestLogic;
import tconstruct.tools.logic.ToolStationLogic;
import tconstruct.util.config.PHConstruct;

/**
 * What is a storage? Every block with at least nine slots that all accept the same, plus drawers and barrels. This way
 * no list of all chests is needed, and mods that are added later fit in on their own. Exceptions are in the config.
 */
public final class StorageRule {

    public enum Kind {
        /** Not a storage, for example a machine. */
        NONE,
        /** Every slot is a normal slot. */
        CHEST,
        /** Drawers and barrels: one slot to put in, one to take out, behind them much more than one stack. */
        BULK
    }

    private static final int MIN_SLOTS = 9;

    private static final Class<?> GREGTECH_MACHINE = findClass(
        "gregtech.api.interfaces.tileentity.IGregTechTileEntity");
    private static final Class<?> DRAWERS = findClass("com.jaquadro.minecraft.storagedrawers.api.storage.IDrawerGroup");
    private static final Class<?> BARREL = findClass("mcp.mobius.betterbarrels.common.blocks.TileEntityBarrel");

    /** Per block and metadata, whether all slots accept the same. */
    private static final Map<Block, Map<Integer, Boolean>> UNIFORM_SLOTS = new HashMap<>();

    private StorageRule() {}

    /** The mod for it may not exist, then it is not one of its chests either. */
    @Nullable
    private static Class<?> findClass(String name) {
        try {
            return Class.forName(name, false, StorageRule.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError missing) {
            return null;
        }
    }

    /** Runs on the server, once per neighbor when the window is opened. */
    public static Kind kindOf(World world, TileEntity chest) {
        if (!(chest instanceof IInventory inventory)) return Kind.NONE;
        Block block = world.getBlock(chest.xCoord, chest.yCoord, chest.zCoord);
        String name = Block.blockRegistry.getNameForObject(block);
        // For machines from GregTech this is their ID
        String nameWithMeta = name + ":" + block.getDamageValue(world, chest.xCoord, chest.yCoord, chest.zCoord);
        if (isListed(DayCraftingStationConfig.Storage.never, name, nameWithMeta)) return Kind.NONE;
        if (isLockedByTinkers(chest)) return Kind.NONE;
        if (isListed(DayCraftingStationConfig.Storage.always, name, nameWithMeta)) return kindOfListed(chest);
        if (isMachine(chest)) return Kind.NONE;
        if (isBulk(chest)) return Kind.BULK;
        boolean isChest = inventory.getSizeInventory() >= MIN_SLOTS && hasUniformSlots(world, chest, block);
        return isChest ? Kind.CHEST : Kind.NONE;
    }

    private static boolean isListed(String[] list, String name, String nameWithMeta) {
        for (String line : list) {
            String entry = line.trim();
            if (entry.equals(name) || entry.equals(nameWithMeta)) return true;
        }
        return false;
    }

    private static boolean isLockedByTinkers(TileEntity chest) {
        return PHConstruct.craftingStationBlacklist.contains(nameOf(chest));
    }

    /**
     * A chest for bees has sides like a barrel, but every slot is a normal one, and the free ones have to be visible.
     * If no side reaches all slots, some of them are not meant for items, for example those for circuits.
     */
    private static Kind kindOfListed(TileEntity chest) {
        if (!(chest instanceof ISidedInventory sided)) return Kind.CHEST;
        if (isBulk(chest) || isA(chest, GREGTECH_MACHINE)) return Kind.BULK;
        return sided.getSizeInventory() >= MIN_SLOTS && SidedSlots.anyReachesAll(sided) ? Kind.CHEST : Kind.BULK;
    }

    private static boolean isMachine(TileEntity chest) {
        return chest instanceof CraftingStationLogic || chest instanceof ToolStationLogic
            || chest instanceof PatternChestLogic
            || isA(chest, GREGTECH_MACHINE);
    }

    private static boolean isBulk(TileEntity chest) {
        return chest instanceof ISidedInventory && (isDrawers(chest) || isBarrel(chest));
    }

    /** A block of Storage Drawers, also a controller. */
    static boolean isDrawers(TileEntity chest) {
        return isA(chest, DRAWERS);
    }

    /** A barrel of JABBA. */
    static boolean isBarrel(TileEntity chest) {
        return isA(chest, BARREL);
    }

    private static boolean isA(TileEntity chest, @Nullable Class<?> type) {
        return type != null && type.isInstance(chest);
    }

    /**
     * The question goes to a fresh, empty chest of the same type. In a full one some slots only say no because they are
     * occupied. But an Ender Chest only has an inventory once it stands in the world. Then the placed one answers, and
     * its no only counts for now.
     */
    private static boolean hasUniformSlots(World world, TileEntity chest, Block block) {
        int meta = world.getBlockMetadata(chest.xCoord, chest.yCoord, chest.zCoord);
        Map<Integer, Boolean> known = UNIFORM_SLOTS.computeIfAbsent(block, added -> new HashMap<>());
        Boolean answer = known.get(meta);
        if (answer != null) return answer;
        answer = askFreshChest(world, chest, block, meta);
        if (answer == null && !askPlacedChest(chest)) return false;
        boolean uniform = answer == null || answer;
        known.put(meta, uniform);
        return uniform;
    }

    /** null = it does not answer. */
    @Nullable
    private static Boolean askFreshChest(World world, TileEntity chest, Block block, int meta) {
        try {
            TileEntity fresh = block.createTileEntity(world, meta);
            if (!(fresh instanceof IInventory empty)) return false;
            fresh.setWorldObj(world);
            fresh.xCoord = chest.xCoord;
            fresh.yCoord = chest.yCoord;
            fresh.zCoord = chest.zCoord;
            return empty.getSizeInventory() >= MIN_SLOTS && UniformSlots.in(empty);
        } catch (RuntimeException | LinkageError unfinished) {
            ErrorLog.once("A new one does not answer, asking the placed one", nameOf(chest), unfinished);
            return null;
        }
    }

    private static boolean askPlacedChest(TileEntity chest) {
        try {
            return UniformSlots.in((IInventory) chest);
        } catch (RuntimeException | LinkageError error) {
            ErrorLog.once("This is no storage, it does not answer", nameOf(chest), error);
            return false;
        }
    }

    private static String nameOf(TileEntity chest) {
        return chest.getClass()
            .getName();
    }
}
