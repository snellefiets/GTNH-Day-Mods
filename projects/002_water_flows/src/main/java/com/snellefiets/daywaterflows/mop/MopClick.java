package com.snellefiets.daywaterflows.mop;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.IFluidHandler;

import com.snellefiets.daylib.api.LiquidAmount;
import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.bucket.BucketHandler;
import com.snellefiets.daywaterflows.flow.FlowSwitches;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.pipe.Tank;

/** One right-click with the mop bucket on a block. Only on the server. */
final class MopClick {

    private final World world;
    private final EntityPlayer player;
    private final ItemStack bucket;
    private final int x;
    private final int y;
    private final int z;
    private final ForgeDirection side;

    MopClick(World world, EntityPlayer player, ItemStack bucket, MovingObjectPosition target) {
        this.world = world;
        this.player = player;
        this.bucket = bucket;
        x = target.blockX;
        y = target.blockY;
        z = target.blockZ;
        side = ForgeDirection.getOrientation(target.sideHit);
    }

    /** As much from this block and from around it as still fits in. */
    MopContents mopUpAround(MopContents before) {
        FlowingLiquid liquid = fitting(before);
        int taken = liquid == null ? 0 : BucketHandler.collect(world, x, y, z, before.room());
        return taken == 0 ? before : before.plus(liquid.name, taken);
    }

    /** As much from exactly this block as still fits in. */
    MopContents mopUpHere(MopContents before) {
        LiquidAmount taken = fitting(before) == null ? LiquidAmount.EMPTY
            : WorldLiquid.take(world, x, y, z, before.room());
        return taken.isEmpty() ? before : before.plus(taken.name(), taken.steps());
    }

    /** The liquid in this block, {@code null} if nothing of it may go into the bucket. */
    private FlowingLiquid fitting(MopContents before) {
        FlowingLiquid liquid = FlowingLiquids.of(world.getBlock(x, y, z));
        boolean fits = liquid != null && FlowSwitches.isSwitchedOn(liquid)
            && before.fits(liquid.name)
            && mayEdit(x, y, z);
        return fits ? liquid : null;
    }

    /** Into a tank, into the liquid in view or in front of the ground or the wall. */
    MopContents pourOut(MopContents before) {
        FlowingLiquid liquid = before.isEmpty() ? null : FlowingLiquids.of(before.liquid);
        if (liquid == null || !FlowSwitches.isSwitchedOn(liquid)) {
            return before;
        }
        if (world.getTileEntity(x, y, z) instanceof IFluidHandler tank) {
            return before.pouredInto(Tank.at(tank, side));
        }
        boolean isLiquid = world.getBlock(x, y, z)
            .getMaterial()
            .isLiquid();
        return isLiquid ? pourOut(before, liquid, x, y, z)
            : pourOut(before, liquid, x + side.offsetX, y + side.offsetY, z + side.offsetZ);
    }

    /**
     * What does not fit into that block runs beside it. Only if there is no room around it either, the rest stays in
     * the bucket.
     */
    private MopContents pourOut(MopContents before, FlowingLiquid liquid, int toX, int toY, int toZ) {
        if (!mayEdit(toX, toY, toZ)) {
            return before;
        }
        if (BucketHandler.pourAll(world, toX, toY, toZ, liquid, before.steps)) {
            return MopContents.EMPTY;
        }
        int remaining = WorldLiquid.insert(world, toX, toY, toZ, before.liquid, before.steps);
        return remaining == before.steps ? before : before.minus(before.steps - remaining);
    }

    private boolean mayEdit(int thereX, int thereY, int thereZ) {
        return player.canPlayerEdit(thereX, thereY, thereZ, side.ordinal(), bucket);
    }
}
