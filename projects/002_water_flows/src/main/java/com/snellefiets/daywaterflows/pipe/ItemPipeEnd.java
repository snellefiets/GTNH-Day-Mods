package com.snellefiets.daywaterflows.pipe;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylib.api.FluidConnection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The item for intake and outlet. When placing, it is the only one to know which block was clicked. */
public class ItemPipeEnd extends ItemBlock {

    public ItemPipeEnd(Block block) {
        super(block);
    }

    /** The clicked pipe connects right away. In GregTech itself you would have to sneak for that. */
    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int meta) {
        int clickedSide = side ^ 1;
        int opening = BlockPipeEnd.opening(world, x, y, z, clickedSide, player);
        if (!super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, opening)) {
            return false;
        }
        if (!world.isRemote) {
            FluidConnection.connect(world, x, y, z, ForgeDirection.getOrientation(clickedSide));
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        String hint = getUnlocalizedName(stack) + ".hint";
        lines.add(StatCollector.translateToLocalFormatted(hint, PipeSettings.CURRENT.litersPerSecond()));
        lines.add(StatCollector.translateToLocal(hint + "2"));
        lines.add(StatCollector.translateToLocal("tile.daywaterflows.pipe_end.wrench"));
    }
}
