package com.snellefiets.daylib.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.snellefiets.daylib.player.Homes;
import com.snellefiets.daylib.player.ProgressData;
import com.snellefiets.daylib.player.ProgressEvents;

/**
 * How far a player has come and where players live. Nothing is watched or saved until a mod calls {@link #use()}. Only
 * on the server.
 */
public final class PlayerProgress {

    private PlayerProgress() {}

    /** Call this in init if your mod asks any of the questions below. */
    public static void use() {
        ProgressEvents.register();
    }

    /** The best machine this player has had in the inventory or has clicked on. It never goes down again. */
    public static Stage stage(World world, EntityPlayer player) {
        ProgressData data = ProgressData.find(world.mapStorage);
        return data == null ? Stage.STONE : data.stage(player.getUniqueID());
    }

    /** Has any player spent at least half an hour this close to here? Only knows the Overworld. */
    public static boolean isHomeWithin(World world, double x, double z, double blocks) {
        ProgressData data = ProgressData.find(world.mapStorage);
        return data != null && data.isHomeWithin(blocks, x, z);
    }

    /**
     * The home of this player that is closest to here, in the Overworld.
     *
     * @return null if there is none yet. The height is always 0
     */
    public static Vec3 closestHome(World world, EntityPlayer player, double x, double z) {
        ProgressData data = ProgressData.find(world.mapStorage);
        if (data == null) return null;
        Homes.Place home = data.homes(player.getUniqueID())
            .closestHome(x, z);
        return home == null ? null : Vec3.createVectorHelper(home.x, 0, home.z);
    }

    /**
     * For Day Camps, which kept this itself up to 0.3.2. What it has saved is added to what the Lib knows.
     *
     * @param saved the contents of data/daycamps_players.dat
     */
    public static void takeOver(World world, NBTTagCompound saved) {
        ProgressData.of(world.mapStorage)
            .merge(saved);
    }
}
