package com.snellefiets.daywaterflows.pipe;

import java.util.Arrays;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.IFluidHandler;

import com.gtnewhorizon.gtnhlib.api.BlockModelInfo;
import com.snellefiets.daylib.api.FluidConnection;
import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.MachineBlock;
import com.snellefiets.daylib.api.Wrench;
import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.client.PipeEndModel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.util.GTUtility;

/** Intake or outlet. The metadata holds the side of the opening, 0 to 5 as in Minecraft. */
public class BlockPipeEnd extends MachineBlock implements ITileEntityProvider, BlockModelInfo {

    private static final ForgeDirection[] NO_SIDES = {};

    private final String name;
    private final Supplier<TilePipeEnd> tile;

    public BlockPipeEnd(String name, Supplier<TilePipeEnd> tile) {
        super(DayWaterFlows.MOD_ID, name);
        this.name = name;
        this.tile = tile;
        setBlockTextureName("gregtech:iconsets/MACHINE_BRONZE_SIDE");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return tile.get();
    }

    // region Appearance

    /** In the world and in the inventory GTNHLib draws the model from blockstates. */
    @Override
    public final boolean nhlib$isModeled() {
        return true;
    }

    /** Stays empty: if GTNHLib remembers the model itself, getIcon only returns the picture for "missing". */
    @Override
    public final void nhlib$setModeled(boolean hasModel) {}

    /** For everything that knows no models, such as the map. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == meta ? PipeEndModel.sprite(name + "_front") : super.getIcon(side, meta);
    }

    // endregion
    // region Placing and breaking

    /**
     * @param clickedSide the side on which the clicked block lies
     * @return the block is placed with this metadata
     */
    static int opening(World world, int x, int y, int z, int clickedSide, EntityLivingBase player) {
        int towardsPlayer = BlockPistonBase.determineOrientation(world, x, y, z, player);
        return neighbor(world, x, y, z, ForgeDirection.getOrientation(clickedSide)).opening(clickedSide, towardsPlayer);
    }

    private static ClickedNeighbor neighbor(World world, int x, int y, int z, ForgeDirection side) {
        TileEntity there = world.getTileEntity(x + side.offsetX, y + side.offsetY, z + side.offsetZ);
        if (there instanceof TilePipeEnd || FluidConnection.pipe(world, x, y, z, side) != null) {
            return ClickedNeighbor.PIPE;
        }
        return there instanceof IFluidHandler handler && !(there instanceof IPowerUnit)
            && ClickedNeighbor.holdsFluid(handler.getTankInfo(side.getOpposite())) ? ClickedNeighbor.TANK
                : ClickedNeighbor.OTHER;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world.getTileEntity(x, y, z) instanceof TilePipeEnd pipeEnd) {
            pipeEnd.spill();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    // endregion
    // region Wrench

    /**
     * The one of GregTech turns the block already before, through {@link #rotateBlock}, only the wrenches of other mods
     * arrive here. Otherwise a right-click tells what is going on. With a block in the hand it is placed.
     */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!(world.getTileEntity(x, y, z) instanceof TilePipeEnd pipeEnd)) {
            return false;
        }
        if (Wrench.isHeldBy(player)) {
            if (!world.isRemote) {
                ForgeDirection clicked = ForgeDirection.getOrientation(side);
                Wrench.turn(pipeEnd, player, GTUtility.determineWrenchingSide(clicked, hitX, hitY, hitZ));
            }
            return true;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() instanceof ItemBlock) {
            return false;
        }
        if (!world.isRemote) {
            player.addChatComponentMessage(
                pipeEnd.report()
                    .line());
        }
        return true;
    }

    @Override
    public ForgeDirection[] getValidRotations(World world, int x, int y, int z) {
        if (!(world.getTileEntity(x, y, z) instanceof TilePipeEnd pipeEnd)) {
            return NO_SIDES;
        }
        return Arrays.stream(ForgeDirection.VALID_DIRECTIONS)
            .filter(pipeEnd::isValidFacing)
            .toArray(ForgeDirection[]::new);
    }

    @Override
    public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection target) {
        if (!(world.getTileEntity(x, y, z) instanceof TilePipeEnd pipeEnd) || !pipeEnd.isValidFacing(target)) {
            return false;
        }
        pipeEnd.setFrontFacing(target);
        return true;
    }

    // endregion
}
