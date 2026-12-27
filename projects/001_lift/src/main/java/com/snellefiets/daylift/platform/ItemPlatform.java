package com.snellefiets.daylift.platform;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.DayLiftItems;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.RailMeta;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.TrackMap;
import com.snellefiets.daylift.track.TrackPart;
import com.snellefiets.daylift.track.WorldView;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The platform as an item. A right click on a side with a frame hangs it in front, in the floor above. */
public class ItemPlatform extends Item {

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        DayLift.proxy.showBuildingRules(DayLiftItems.PLATFORM, lines);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        StopPoint stopPoint = new StopPoint(new BlockPos(x, y, z), ForgeDirection.getOrientation(side));
        TrackPart part = WorldView.partAt(world, stopPoint.rail);
        if (part == null || !part.hasStopPoint(stopPoint.face)) return false;
        BlockPos inFront = stopPoint.inFront();
        boolean mayBuild = world.canMineBlock(player, inFront.x, inFront.y, inFront.z)
            && player.canPlayerEdit(inFront.x, inFront.y, inFront.z, side, stack);
        if (!mayBuild || !WorldView.isFree(world, inFront)) return false;
        if (world.isRemote) return true;
        TrackMap map = TrackMap.of(world);
        int platforms = map.platforms()
            .count(map.searchAgain(stopPoint.rail));
        if (platforms > 0) {
            player.addChatComponentMessage(new ChatComponentTranslation("daylift.message.already_has_platform"));
            return true;
        }
        // In the floor it faces the player, on the wall always away from it
        ForgeDirection towardsPlayer = RailMeta.front(RailMeta.facingPlayer(player));
        world.spawnEntityInWorld(new EntityPlatform(world, stopPoint, towardsPlayer));
        --stack.stackSize;
        return true;
    }
}
