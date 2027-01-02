package com.snellefiets.dayblocklabels.label;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.snellefiets.dayblocklabels.DayBlockLabels;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Attaches labels. */
public class ItemLabel extends ItemBlock {

    private static final int TOOLTIP_LINES = 3;

    public ItemLabel(Block block) {
        super(block);
    }

    /**
     * Is called before the block, so a chest does not open. If the client says yes here, the server does not hear
     * about it. That is why the click is sent to it separately.
     */
    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            DayBlockLabels.proxy.sendClick(x, y, z, side, stack, hitX, hitY, hitZ);
        } else {
            attach(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
        }
        return true;
    }

    private void attach(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX,
        float hitY, float hitZ) {
        // The client can send any side
        if (side < 0 || side >= BlockFace.SIDES) return;
        int tx = x + Measuring.dx(side);
        int ty = y + Measuring.dy(side);
        int tz = z + Measuring.dz(side);
        if (ty < 0 || ty >= world.getHeight() || !AttachRules.canHold(world, x, y, z)) return;
        if (!player.canPlayerEdit(tx, ty, tz, side, stack)) return;

        int facing = AttachRules.facing(player.rotationYaw);
        BlockFace face = Measuring.face(world, x, y, z, side, facing);
        Label label = AttachRules.labelOn(face, side, facing, hitX, hitY, hitZ);
        if (label == null) return;

        TileLabel tile = BlockLabel.tileAt(world, tx, ty, tz);
        if (tile == null) {
            if (!AttachRules.isFree(world, tx, ty, tz)) return;
            if (!world.setBlock(tx, ty, tz, field_150939_a, 0, 3)) return;
            tile = BlockLabel.tileAt(world, tx, ty, tz);
        }
        if (tile == null || tile.label(side) != null) return;

        tile.attach(label);
        playSound(world, tx, ty, tz);
        if (!player.capabilities.isCreativeMode) stack.stackSize--;
    }

    private void playSound(World world, int x, int y, int z) {
        world.playSoundEffect(
            x + 0.5,
            y + 0.5,
            z + 0.5,
            field_150939_a.stepSound.func_150496_b(),
            (field_150939_a.stepSound.getVolume() + 1.0F) / 2.0F,
            field_150939_a.stepSound.getPitch() * 0.8F);
    }

    /** It is never placed like an ordinary block. */
    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        for (int i = 1; i <= TOOLTIP_LINES; i++) {
            lines.add(StatCollector.translateToLocal(getUnlocalizedName() + ".tooltip" + i));
        }
    }
}
