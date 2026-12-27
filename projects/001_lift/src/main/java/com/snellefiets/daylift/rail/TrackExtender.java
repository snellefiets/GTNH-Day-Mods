package com.snellefiets.daylift.rail;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.DayLiftBlocks;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.ClickSpot;
import com.snellefiets.daylift.track.EndChoice;
import com.snellefiets.daylift.track.RailEnd;
import com.snellefiets.daylift.track.TrackEnd;
import com.snellefiets.daylift.track.TrackPartType;
import com.snellefiets.daylift.track.WorldView;

/** A right-click on the track with a part: it goes to the end that was clicked towards. Only runs on the server. */
final class TrackExtender {

    /** At this height Minecraft does not let you place solid blocks anymore. */
    private static final int BUILD_LIMIT = 255;

    private final World world;
    private final EntityPlayer player;
    private final ItemStack stack;

    TrackExtender(World world, EntityPlayer player, ItemStack stack) {
        this.world = world;
        this.player = player;
        this.stack = stack;
    }

    void extendFrom(BlockPos pos, ClickSpot spot) {
        RailEnd towards = EndChoice
            .of(WorldView.partAt(world, pos), heldPart().type, spot, end -> WorldView.isConnected(world, pos, end));
        TrackEnd trackEnd = TrackEnd.find(pos, towards, at -> WorldView.partAt(world, at), this::isLoaded);
        switch (trackEnd.kind) {
            case NOT_LOADED -> tell("daylift.message.end_not_loaded");
            case LOOP -> tell("daylift.message.closed_loop");
            case OPEN -> extend(trackEnd.pos.plus(trackEnd.end.direction), trackEnd.end);
        }
    }

    /** Above and below the world there is nothing to load. */
    private boolean isLoaded(BlockPos pos) {
        return !isInWorld(pos) || WorldView.isLoaded(world, pos);
    }

    private static boolean isInWorld(BlockPos pos) {
        return pos.y >= 0 && pos.y < BUILD_LIMIT;
    }

    /** @param end of the last part, it leads to this spot */
    private void extend(BlockPos pos, RailEnd end) {
        int meta = heldPart().type.metaWithEnd(end.counterpart());
        if (!isInWorld(pos) || !hasRoom(pos, end.direction)) {
            tell("daylift.message.no_room", pos.x, pos.y, pos.z);
        } else if (meta == TrackPartType.NO_META) {
            // Only the edges do not fit everywhere: no inner one on top of the column, no outer one below it
            Block correct = end.direction == ForgeDirection.UP ? DayLiftBlocks.outerEdge : DayLiftBlocks.innerEdge;
            // The name is only translated by the client of the player
            tell("daylift.message.wrong_rail", new ChatComponentTranslation(correct.getUnlocalizedName() + ".name"));
        } else if (world.canMineBlock(player, pos.x, pos.y, pos.z)) {
            // Minecraft only asks for the clicked block whether it is in the spawn protection
            place(pos.plus(end.direction.getOpposite()), end.direction, meta);
        }
    }

    private boolean hasRoom(BlockPos pos, ForgeDirection from) {
        return world.canPlaceEntityOnSide(heldPart(), pos.x, pos.y, pos.z, false, from.ordinal(), null, stack);
    }

    /** Perfectly normal placing on the last part, so area protection applies too. */
    private void place(BlockPos last, ForgeDirection side, int meta) {
        int before = stack.stackSize;
        ((ItemTrackPart) stack.getItem()).place(stack, player, world, last.x, last.y, last.z, side, meta);
        if (player.capabilities.isCreativeMode) stack.stackSize = before;
    }

    private BlockTrackPart heldPart() {
        return ((ItemTrackPart) stack.getItem()).part();
    }

    private void tell(String text, Object... values) {
        player.addChatComponentMessage(new ChatComponentTranslation(text, values));
    }
}
