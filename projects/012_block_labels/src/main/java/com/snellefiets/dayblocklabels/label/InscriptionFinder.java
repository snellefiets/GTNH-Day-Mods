package com.snellefiets.dayblocklabels.label;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.snellefiets.dayblocklabels.api.LabelContent;
import com.snellefiets.dayblocklabels.api.Marked;

/** Finds what the labels on a block call it. */
public final class InscriptionFinder {

    private InscriptionFinder() {}

    /** @return never an empty one in it. The label on this side comes first, the other half of a double chest last */
    public static List<Inscription> inscriptions(IBlockAccess world, int x, int y, int z, int side) {
        List<Inscription> found = new ArrayList<>();
        collect(found, world, x, y, z, side);
        if (world.getTileEntity(x, y, z) instanceof TileEntityChest chest) {
            TileEntityChest other = otherHalf(chest);
            if (other != null) collect(found, world, other.xCoord, other.yCoord, other.zCoord, side);
        }
        return found;
    }

    /**
     * @return the items of each label that has some. In the same order from everywhere: the first half of a double
     *         chest comes first, on each half the sides from 0 to 5
     */
    private static List<List<ItemStack>> icons(IBlockAccess world, int x, int y, int z) {
        List<List<ItemStack>> found = new ArrayList<>();
        for (ChunkPosition place : places(world, x, y, z)) {
            for (Label label : labelsOn(world, place.chunkPosX, place.chunkPosY, place.chunkPosZ, 0)) {
                List<ItemStack> items = label.items();
                if (!items.isEmpty()) found.add(items);
            }
        }
        return found;
    }

    /** @return what the labels on this block show, empty while something around it is not loaded */
    public static LabelContent content(World world, int x, int y, int z) {
        if (!MarkedKeeper.isSurroundingLoaded(world, new ChunkPosition(x, y, z))) return LabelContent.EMPTY;
        Marked marked = marked(world, x, y, z);
        return new LabelContent(marked == null ? "" : marked.name(), icons(world, x, y, z));
    }

    /** @return what the labels on this block make of it, {@code null} if they call it nothing */
    static Marked marked(IBlockAccess world, int x, int y, int z) {
        List<ChunkPosition> places = places(world, x, y, z);
        ChunkPosition first = places.get(0);
        List<Inscription> inscriptions = inscriptions(world, first.chunkPosX, first.chunkPosY, first.chunkPosZ, 0);
        return inscriptions.isEmpty() ? null : merged(places, inscriptions);
    }

    /** Both halves of a double chest give the same answer in the same order. */
    private static List<ChunkPosition> places(IBlockAccess world, int x, int y, int z) {
        ChunkPosition place = new ChunkPosition(x, y, z);
        TileEntityChest other = world.getTileEntity(x, y, z) instanceof TileEntityChest chest ? otherHalf(chest) : null;
        if (other == null) return Arrays.asList(place);
        ChunkPosition second = new ChunkPosition(other.xCoord, other.yCoord, other.zCoord);
        boolean isFirst = x + z < other.xCoord + other.zCoord;
        return isFirst ? Arrays.asList(place, second) : Arrays.asList(second, place);
    }

    /** Several labels on one block are one entry: the first name counts, every word is there once. */
    static Marked merged(List<ChunkPosition> places, List<Inscription> inscriptions) {
        String name = "";
        List<String> textLabels = new ArrayList<>();
        List<String> tags = new ArrayList<>();
        for (Inscription inscription : inscriptions) {
            if (name.isEmpty()) {
                name = inscription.name();
            } else {
                addOnce(textLabels, inscription.name());
            }
            for (String textLabel : inscription.textLabels()) addOnce(textLabels, textLabel);
            for (String tag : inscription.tags()) addOnce(tags, tag);
        }
        String chosen = name;
        textLabels.removeIf(chosen::equalsIgnoreCase);
        return new Marked(places, name, textLabels, tags);
    }

    private static void addOnce(List<String> words, String word) {
        if (word.isEmpty()) return;
        for (String existing : words) if (existing.equalsIgnoreCase(word)) return;
        words.add(word);
    }

    private static void collect(List<Inscription> found, IBlockAccess world, int x, int y, int z, int firstSide) {
        for (Label label : labelsOn(world, x, y, z, firstSide)) {
            if (label.isInscribed()) found.add(label.inscription());
        }
    }

    private static List<Label> labelsOn(IBlockAccess world, int x, int y, int z, int firstSide) {
        List<Label> found = new ArrayList<>();
        for (int i = 0; i < BlockFace.SIDES; i++) {
            int side = (firstSide + i) % BlockFace.SIDES;
            TileLabel tile = BlockLabel
                .tileAt(world, x + Measuring.dx(side), y + Measuring.dy(side), z + Measuring.dz(side));
            Label label = tile == null ? null : tile.label(side);
            if (label != null) found.add(label);
        }
        return found;
    }

    private static TileEntityChest otherHalf(TileEntityChest chest) {
        chest.checkForAdjacentChests();
        if (chest.adjacentChestXNeg != null) return chest.adjacentChestXNeg;
        if (chest.adjacentChestXPos != null) return chest.adjacentChestXPos;
        return chest.adjacentChestZNeg != null ? chest.adjacentChestZNeg : chest.adjacentChestZPos;
    }
}
