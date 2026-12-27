package com.snellefiets.daylift.rail;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.structurelib.structure.ISpecialItemBlock;
import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.TrackPartType;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A part of the track as an item. Decides where it points when placed. The item always has damage 0. */
public class ItemTrackPart extends ItemBlock implements ISpecialItemBlock {

    /** Already known in advance when extending. Only on the server, otherwise {@link BlockTrackPart#NONE}. */
    private int presetMeta = TrackPartType.NO_META;

    public ItemTrackPart(Block block) {
        super(block);
    }

    BlockTrackPart part() {
        return (BlockTrackPart) field_150939_a;
    }

    /** Places it with fixed metadata at this side of the block, otherwise like by hand. */
    void place(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, ForgeDirection side, int meta) {
        presetMeta = meta;
        try {
            stack.tryPlaceItemIntoWorld(player, world, x, y, z, side.ordinal(), 0.5F, 0.5F, 0.5F);
        } finally {
            presetMeta = TrackPartType.NO_META;
        }
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int meta) {
        // In single player the client uses the same item, but the preset only applies to the server
        BlockPos pos = new BlockPos(x, y, z);
        int directionMeta = world.isRemote ? TrackPartType.NO_META : presetMeta;
        if (directionMeta == TrackPartType.NO_META) {
            ForgeDirection clicked = ForgeDirection.getOrientation(side)
                .getOpposite();
            directionMeta = part().metaConnectingTo(world, pos, clicked);
        }
        if (directionMeta == TrackPartType.NO_META) directionMeta = part().metaByDefault(world, pos, player);
        return super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, directionMeta);
    }

    /** Otherwise the hologram projector looks in the inventory for an item with the direction as damage. */
    @Override
    public int getItemMetaFromBlockMeta(Block block, int blockMeta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        DayLift.proxy.showBuildingRules(part().name, lines);
    }
}
