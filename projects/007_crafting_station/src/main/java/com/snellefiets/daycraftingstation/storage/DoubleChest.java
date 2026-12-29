package com.snellefiets.daycraftingstation.storage;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.Nullable;

/** Finds the other half of a chest, also for double chests from other mods. Day Inventory has the same rule. */
final class DoubleChest {

    private static final ForgeDirection[] HORIZONTAL_SIDES = { ForgeDirection.WEST, ForgeDirection.NORTH,
        ForgeDirection.EAST, ForgeDirection.SOUTH };

    /**
     * A chest remembers its other half in these. Every mod names the field differently, but it always has the type of
     * the chest itself, as with the chest of Minecraft.
     */
    private static final ClassValue<List<Field>> NEIGHBORS = new ClassValue<List<Field>>() {

        @Override
        protected List<Field> computeValue(Class<?> chest) {
            List<Field> found = new ArrayList<>();
            for (Class<?> type = chest; type != TileEntity.class; type = type.getSuperclass()) {
                for (Field field : fieldsOf(type)) {
                    if (field.getType() != type || Modifier.isStatic(field.getModifiers())) continue;
                    field.setAccessible(true);
                    found.add(field);
                }
            }
            return found;
        }
    };

    private DoubleChest() {}

    /** Both halves, the one in the west or north first, or only the chest itself. */
    static List<TileEntity> halves(World world, TileEntity chest) {
        List<TileEntity> halves = new ArrayList<>(2);
        halves.add(chest);
        Block block = world.getBlock(chest.xCoord, chest.yCoord, chest.zCoord);
        for (ForgeDirection side : HORIZONTAL_SIDES) {
            int x = chest.xCoord + side.offsetX;
            int z = chest.zCoord + side.offsetZ;
            // Minecraft asks the same question when it opens the window of a double chest
            if (!world.blockExists(x, chest.yCoord, z) || world.getBlock(x, chest.yCoord, z) != block) continue;
            TileEntity neighbor = world.getTileEntity(x, chest.yCoord, z);
            if (neighbor == null || neighbor.getClass() != chest.getClass()) continue;
            if (!(block instanceof BlockChest) && !knows(chest, neighbor) && !knows(neighbor, chest)) continue;
            halves.add(side.offsetX + side.offsetZ < 0 ? 0 : 1, neighbor);
            break;
        }
        return halves;
    }

    private static boolean knows(TileEntity chest, @Nullable TileEntity neighbor) {
        try {
            for (Field field : NEIGHBORS.get(chest.getClass())) {
                if (field.get(chest) == neighbor) return true;
            }
            return false;
        } catch (IllegalAccessException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static Field[] fieldsOf(Class<?> type) {
        try {
            return type.getDeclaredFields();
        } catch (LinkageError missing) {
            ErrorLog
                .once("This class needs a mod that is missing, its other half stays unknown", type.getName(), missing);
            return new Field[0];
        }
    }
}
