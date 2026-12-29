package com.snellefiets.daycraftingstation.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.Nullable;

/**
 * Goes through the places around a block, also across edges and corners. Runs on the server, only when the window is
 * opened.
 */
final class StorageSearch {

    /** The 26 places around it: first the six faces in the order of Tinkers, then edges, then corners. */
    static final List<Offset> AROUND = around();

    private static final int NO_SIDE = -1;

    private final World world;
    private final int x;
    private final int y;
    private final int z;
    private final EntityPlayer player;
    private final Set<TileEntity> seen = Collections.newSetFromMap(new IdentityHashMap<>());

    StorageSearch(World world, int x, int y, int z, EntityPlayer player) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.player = player;
    }

    private static List<Offset> around() {
        List<Offset> places = new ArrayList<>();
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            places.add(new Offset(side.offsetX, side.offsetY, side.offsetZ));
        }
        List<Offset> diagonal = new ArrayList<>();
        for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) addDiagonalsOfRow(diagonal, y, z);
        }
        diagonal.sort(Comparator.comparingInt(Offset::distance));
        places.addAll(diagonal);
        return places;
    }

    private static void addDiagonalsOfRow(List<Offset> places, int y, int z) {
        for (int x = -1; x <= 1; x++) {
            Offset place = new Offset(x, y, z);
            if (place.distance() > 1) places.add(place);
        }
    }

    /** null = there is no storage, or it was already found as the other half of a double chest. */
    @Nullable
    Storage visit(Offset place) {
        int chestX = x + place.x;
        int chestY = y + place.y;
        int chestZ = z + place.z;
        if (!world.blockExists(chestX, chestY, chestZ)) return null;
        TileEntity chest = world.getTileEntity(chestX, chestY, chestZ);
        if (chest == null || chest.isInvalid() || seen.contains(chest)) return null;
        Storage storage = storageOf(chest, place);
        return storage != null && storage.isUsable(player) ? storage : null;
    }

    @Nullable
    private Storage storageOf(TileEntity chest, Offset place) {
        StorageRule.Kind kind = StorageRule.kindOf(world, chest);
        if (kind == StorageRule.Kind.NONE) return null;
        if (kind == StorageRule.Kind.BULK) {
            int side = sideTowardsStation((ISidedInventory) chest, place);
            return side == NO_SIDE ? null : new BulkStorage(chest, new Offset[] { place }, side);
        }
        List<TileEntity> halves = DoubleChest.halves(world, chest);
        seen.addAll(halves);
        return new Storage(halves, positions(chest, halves));
    }

    /** The half that touches the station comes first, the location in the window depends on that one. */
    private Offset[] positions(TileEntity touching, List<TileEntity> halves) {
        List<TileEntity> all = new ArrayList<>(halves);
        all.remove(touching);
        all.add(0, touching);
        return all.stream()
            .map(half -> new Offset(half.xCoord - x, half.yCoord - y, half.zCoord - z))
            .toArray(Offset[]::new);
    }

    /** Diagonally two or three sides point to the station, then the first one that offers something counts. */
    private static int sideTowardsStation(ISidedInventory chest, Offset place) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            boolean towardsStation = side.offsetX * place.x + side.offsetY * place.y + side.offsetZ * place.z < 0;
            if (towardsStation && SidedSlots.of(chest, side.ordinal()).length > 0) return side.ordinal();
        }
        return NO_SIDE;
    }
}
