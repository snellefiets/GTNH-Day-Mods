package com.snellefiets.daylift.buildguide;

import java.util.function.ToIntFunction;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;

import com.gtnewhorizon.structurelib.StructureLibAPI;
import com.gtnewhorizon.structurelib.structure.AutoPlaceEnvironment;
import com.gtnewhorizon.structurelib.structure.ICustomBlockSetting;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.StructureUtility;
import com.snellefiets.daylift.rail.BlockGuideRail;
import com.snellefiets.daylift.rail.TileGuideRailWithButton;
import com.snellefiets.daylift.track.RailMeta;

/** A block of the lift. Unlike the ready-made elements of StructureLib, it also matters where it points. */
final class LiftElement implements IStructureElement<TileGuideRailWithButton> {

    private final Block block;
    /** The metadata that match a front of the column. */
    private final ToIntFunction<ForgeDirection> metaForFront;

    /** @param block has to support {@link ICustomBlockSetting}, otherwise StructureLib turns it the wrong way */
    <B extends Block & ICustomBlockSetting> LiftElement(B block, ToIntFunction<ForgeDirection> metaForFront) {
        this.block = block;
        this.metaForFront = metaForFront;
    }

    private int meta(TileGuideRailWithButton button) {
        return metaForFront.applyAsInt(button.columnFront());
    }

    @Override
    public boolean check(TileGuideRailWithButton button, World world, int x, int y, int z) {
        Block there = world.getBlock(x, y, z);
        int metaThere = world.getBlockMetadata(x, y, z);
        // A rail with a button is as good as one without everywhere
        if (block instanceof BlockGuideRail && there instanceof BlockGuideRail) {
            return RailMeta.columnFront(metaThere) == button.columnFront();
        }
        return there == block && metaThere == meta(button);
    }

    @Override
    public boolean couldBeValid(TileGuideRailWithButton button, World world, int x, int y, int z,
        ItemStack projectors) {
        return check(button, world, x, y, z);
    }

    @Override
    public boolean spawnHint(TileGuideRailWithButton button, World world, int x, int y, int z, ItemStack projectors) {
        StructureLibAPI.hintParticle(world, x, y, z, block, meta(button));
        return true;
    }

    /** In creative mode and in NEI. */
    @Override
    public boolean placeBlock(TileGuideRailWithButton button, World world, int x, int y, int z, ItemStack projectors) {
        if (!check(button, world, x, y, z)) ((ICustomBlockSetting) block).setBlock(world, x, y, z, meta(button));
        return true;
    }

    /** From the inventory of the player. */
    @Override
    public PlaceResult survivalPlaceBlock(TileGuideRailWithButton button, World world, int x, int y, int z,
        ItemStack projectors, AutoPlaceEnvironment environment) {
        if (check(button, world, x, y, z)) return PlaceResult.SKIP;
        EntityPlayer player = environment.getActor();
        if (player instanceof EntityPlayerMP && isProtected(button, world, x, y, z, player)) {
            return PlaceResult.REJECT;
        }
        return StructureUtility.survivalPlaceBlock(
            block,
            meta(button),
            world,
            x,
            y,
            z,
            environment.getSource(),
            player,
            environment.getChatter());
    }

    /** StructureLib places the block without firing the usual event. But protected areas only listen to that one. */
    private boolean isProtected(TileGuideRailWithButton button, World world, int x, int y, int z, EntityPlayer player) {
        BlockSnapshot placed = new BlockSnapshot(world, x, y, z, block, meta(button));
        return ForgeEventFactory.onPlayerBlockPlace(player, placed, ForgeDirection.UP)
            .isCanceled();
    }
}
