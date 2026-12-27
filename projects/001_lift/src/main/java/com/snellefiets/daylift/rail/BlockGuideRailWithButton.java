package com.snellefiets.daylift.rail;

import net.minecraft.block.ITileEntityProvider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylib.DayLibBlocks;
import com.snellefiets.daylib.api.Wrench;
import com.snellefiets.daylift.DayLiftItems;
import com.snellefiets.daylift.platform.Calling;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.ButtonLight;
import com.snellefiets.daylift.track.StopPoint;

/** A rail with a bronze button to call the platform. Otherwise it behaves exactly the same. */
public class BlockGuideRailWithButton extends BlockGuideRail implements ITileEntityProvider {

    public BlockGuideRailWithButton(String name, String front, String horizontal) {
        super(name, front, horizontal);
    }

    @Override
    boolean hasButton() {
        return true;
    }

    /** With a part of the lift or a wrench in the hand it builds, otherwise the front calls the platform. */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ)) return true;
        ForgeDirection clicked = ForgeDirection.getOrientation(side);
        boolean isFront = type.hasFace(world.getBlockMetadata(x, y, z), clicked);
        if (!isFront || isBuilding(player.getCurrentEquippedItem())) return false;
        if (!world.isRemote) Calling.call(world, new StopPoint(new BlockPos(x, y, z), clicked), player);
        return true;
    }

    private static boolean isBuilding(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        return item instanceof ItemTrackPart || item == DayLiftItems.platform
            || item == Item.getItemFromBlock(DayLibBlocks.steamPowerUnit)
            || Wrench.isWrench(stack);
    }

    @Override
    void setMeta(World world, BlockPos pos, int meta) {
        super.setMeta(world, pos, meta);
        ButtonLight.turnOff(world, pos);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileGuideRailWithButton();
    }
}
