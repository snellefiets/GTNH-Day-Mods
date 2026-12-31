package com.snellefiets.daycraftingstation.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.ErrorLog;
import com.snellefiets.daycraftingstation.storage.Marks;
import com.snellefiets.daycraftingstation.storage.Offset;
import com.snellefiets.daycraftingstation.storage.Tab;

/** Looks up how the storages around the station introduce themselves to the player: name, picture and location. */
final class TabBuilder {

    /** The chest area of Tinkers with this many columns, above that many slots sometimes only with one less. */
    private static final int COLUMNS = 6;
    private static final int SLOTS_WITH_ALL_COLUMNS = 60;
    private static final int WIDTH_PER_SLOT = 18;
    /** The heading stays this far away from the edge. */
    private static final int MARGIN = 2;

    private final World world;
    private final int x;
    private final int y;
    private final int z;
    private final EntityPlayer player;
    private final ViewDirection view;

    private TabBuilder(World world, int x, int y, int z, EntityPlayer player) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.player = player;
        view = ViewDirection.of(player.rotationYaw);
    }

    /** In the order they stand in front of the player. */
    static List<Tab> build(World world, int x, int y, int z, EntityPlayer player, CombinedStorage.Layout layout) {
        TabBuilder builder = new TabBuilder(world, x, y, z, player);
        int[] slots = new int[layout.parts.length];
        for (int storage : layout.storageOf) slots[storage]++;
        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i < slots.length; i++) numbers.add(i);
        numbers.sort(Comparator.comparing(i -> layout.parts[i].positions[0], builder.view.order()));
        List<Tab> tabs = new ArrayList<>();
        for (int i : numbers) tabs.add(builder.tab(i, layout.parts[i], slots[i]));
        return tabs;
    }

    private Tab tab(int number, CombinedStorage.Part part, int slots) {
        Offset position = part.positions[0];
        ItemStack picture = picture(x + position.x, y + position.y, z + position.z);
        Marks marks = BlockLabels.at(world, x + position.x, y + position.y, z + position.z);
        String name = marks.name.isEmpty() ? name(part, picture) : marks.name;
        int columns = slots <= SLOTS_WITH_ALL_COLUMNS ? COLUMNS : COLUMNS - 1;
        String title = shortened(name, columns * WIDTH_PER_SLOT - MARGIN - HeadingIcons.width(marks));
        return new Tab(number, name, title, location(position), picture, marks);
    }

    /**
     * What the mouse wheel would put into the hand on this block. For some blocks this only works with a real look at
     * them.
     */
    @Nullable
    private ItemStack picture(int chestX, int chestY, int chestZ) {
        Block block = world.getBlock(chestX, chestY, chestZ);
        try {
            MovingObjectPosition hit = new MovingObjectPosition(
                chestX,
                chestY,
                chestZ,
                ForgeDirection.UP.ordinal(),
                Vec3.createVectorHelper(chestX + 0.5, chestY + 1, chestZ + 0.5));
            ItemStack picture = block.getPickBlock(hit, world, chestX, chestY, chestZ, player);
            if (picture != null && picture.getItem() != null) return picture;
        } catch (RuntimeException | LinkageError foreign) {
            ErrorLog.once("No picture for this block", Block.blockRegistry.getNameForObject(block), foreign);
        }
        Item item = Item.getItemFromBlock(block);
        return item == null ? null : new ItemStack(item, 1, block.getDamageValue(world, chestX, chestY, chestZ));
    }

    /** The name from the anvil, otherwise the one of the block. Some mods report only a key as their own name. */
    private static String name(CombinedStorage.Part part, @Nullable ItemStack picture) {
        String custom = StatCollector.translateToLocal(part.name)
            .trim();
        boolean isKey = custom.indexOf(' ') < 0 && custom.indexOf('.') >= 0;
        if (!custom.isEmpty() && !isKey) return custom;
        return picture == null ? StatCollector.translateToLocal("daycraftingstation.unknown")
            : picture.getDisplayName();
    }

    private static String shortened(String name, int width) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        if (font.getStringWidth(name) <= width) return name;
        return font.trimStringToWidth(name, width - font.getStringWidth("...")) + "...";
    }

    /** For example "Right, below". */
    private String location(Offset position) {
        List<String> words = new ArrayList<>();
        for (String side : view.sides(position)) {
            words.add(StatCollector.translateToLocal("daycraftingstation.side." + side));
        }
        String location = String.join(", ", words);
        return Character.toUpperCase(location.charAt(0)) + location.substring(1);
    }
}
