package com.snellefiets.daylib.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.SoundResource;
import gregtech.api.interfaces.tileentity.ITurnable;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;

/**
 * For blocks that a wrench turns like the machines of GregTech.
 * <p>
 * The wrench of GregTech turns them on its own, through {@code rotateBlock}. Those of other mods do not, for them
 * {@code onBlockActivated} has to call {@link #turn}.
 */
public final class Wrench {

    /** An electric wrench pays with energy, any other with a point of durability. */
    private static final int EU_PER_TURN = 1000;
    private static final int DAMAGE_PER_TURN = 1;

    private Wrench() {}

    /** Is it a wrench of any mod? */
    public static boolean isHeldBy(EntityPlayer player) {
        return GTUtility.isStackInList(player.getCurrentEquippedItem(), GregTechAPI.sWrenchList);
    }

    /** Does the block go there, and is it not there already? */
    public static boolean canTurn(ITurnable block, ForgeDirection target) {
        return block.isValidFacing(target) && target != block.getFrontFacing();
    }

    /**
     * Turns the block, wears the wrench down and plays the sound. If the block does not go there, nothing happens. Only
     * call it on the server.
     *
     * @param player holds the wrench
     * @param target from {@link GTUtility#determineWrenchingSide}
     */
    public static <T extends TileEntity & ITurnable> void turn(T block, EntityPlayer player, ForgeDirection target) {
        if (!canTurn(block, target) || !GTModHandler
            .damageOrDechargeItem(player.getCurrentEquippedItem(), DAMAGE_PER_TURN, EU_PER_TURN, player)) {
            return;
        }
        block.setFrontFacing(target);
        GTUtility.sendSoundToPlayers(
            block.getWorldObj(),
            SoundResource.GTCEU_OP_WRENCH,
            1.0F,
            1.0F,
            block.xCoord + 0.5,
            block.yCoord + 0.5,
            block.zCoord + 0.5);
    }
}
