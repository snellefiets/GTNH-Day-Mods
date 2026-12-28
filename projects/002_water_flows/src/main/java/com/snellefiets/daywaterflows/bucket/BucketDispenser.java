package com.snellefiets.daywaterflows.bucket;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;

import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/**
 * A dispenser with an empty bucket. If there is a partial block of liquid in front of it, it gets the rest from all
 * around.
 */
public final class BucketDispenser implements IBehaviorDispenseItem {

    /** What was registered for it before, mostly Minecraft itself. */
    private final IBehaviorDispenseItem previous;

    private BucketDispenser(IBehaviorDispenseItem previous) {
        this.previous = previous;
    }

    public static void register() {
        IBehaviorDispenseItem previous = (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry
            .getObject(Items.bucket);
        BlockDispenser.dispenseBehaviorRegistry.putObject(Items.bucket, new BucketDispenser(previous));
    }

    @Override
    public ItemStack dispense(IBlockSource source, ItemStack stack) {
        World world = source.getWorld();
        EnumFacing front = BlockDispenser.func_149937_b(source.getBlockMetadata());
        int x = source.getXInt() + front.getFrontOffsetX();
        int y = source.getYInt() + front.getFrontOffsetY();
        int z = source.getZInt() + front.getFrontOffsetZ();
        FlowingLiquid liquid = LiquidFlow.of(world) == null ? null : FlowingLiquids.of(world.getBlock(x, y, z));
        IBehaviorDispenseItem filler = liquid == null || liquid.name.equals(WorldLiquid.WATER) ? previous
            : new CreosoteFiller(liquid, x, y, z);
        ItemStack filled = BucketHandler.fill(world, x, y, z, () -> filler.dispense(source, stack));
        return filled == null ? filler.dispense(source, stack) : filled;
    }

    /** Minecraft takes creosote for water and would give a bucket of water. Here the right one comes out. */
    private static final class CreosoteFiller extends BehaviorDefaultDispenseItem {

        private final FlowingLiquid liquid;
        private final int x;
        private final int y;
        private final int z;

        CreosoteFiller(FlowingLiquid liquid, int x, int y, int z) {
            this.liquid = liquid;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        /** Otherwise as in Minecraft: if there is nothing full in front, the empty bucket flies out. */
        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            World world = source.getWorld();
            ItemStack full = world.getBlockMetadata(x, y, z) != 0 ? null
                : FluidContainerRegistry.fillFluidContainer(
                    FluidRegistry.getFluidStack(liquid.name, FluidContainerRegistry.BUCKET_VOLUME),
                    new ItemStack(Items.bucket));
            if (full == null) {
                return super.dispenseStack(source, stack);
            }
            world.setBlockToAir(x, y, z);
            if (--stack.stackSize == 0) {
                return full;
            }
            if (((TileEntityDispenser) source.getBlockTileEntity()).func_146019_a(full) < 0) {
                super.dispenseStack(source, full);
            }
            return stack;
        }
    }
}
