package com.snellefiets.daywaterflows.flow;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.util.Constants;

import com.snellefiets.daywaterflows.DayWaterFlows;

/** What the mod remembers about a whole world, in data/daywaterflows.dat. */
public final class WorldFlowState extends WorldSavedData {

    private static final String SEAL_NUMBER = "SealNumber";
    private static final String WAITS_UNTIL = "WaitsUntil";
    private static final String CHOSEN = "Chosen";
    private static final String PAUSED = "Paused";
    private static final String OFF = "Off";
    private static final String RESEAL = "Reseal";

    /** How often everything was to be resealed already. A chunk with a smaller number still has that ahead of it. */
    private int sealNumber;
    /** A chunk with a smaller number stands still until it has been resealed. */
    private int waitsUntil;
    /** {@code null} as long as nobody has chosen here yet. */
    private volatile WorldFlowSettings settings;

    /** Minecraft calls this when loading. */
    public WorldFlowState(String name) {
        super(name);
    }

    static WorldFlowState of(WorldServer world) {
        MapStorage storage = world.mapStorage;
        WorldFlowState state = storage == null ? null
            : (WorldFlowState) storage.loadData(WorldFlowState.class, DayWaterFlows.MOD_ID);
        if (state == null) {
            state = new WorldFlowState(DayWaterFlows.MOD_ID);
            if (storage != null) {
                storage.setData(DayWaterFlows.MOD_ID, state);
            }
        }
        return state;
    }

    // Settings --------------------------------------------------------------------------------

    /** {@code null} as long as nobody has chosen here yet. */
    public WorldFlowSettings settings() {
        return settings;
    }

    /** Has nobody chosen here yet, and is there someone who can? Until then everything stands still. */
    public boolean waitsForChoice() {
        return settings == null && canAsk();
    }

    /**
     * Is someone sitting at the screen here who can be asked? The world itself does not always know that: A new one
     * generates its first chunks before it knows its server.
     */
    private static boolean canAsk() {
        MinecraftServer server = MinecraftServer.getServer();
        return server != null && !server.isDedicatedServer();
    }

    /** Applies from the next tick. */
    public synchronized void choose(WorldFlowSettings chosen) {
        settings = chosen;
        markDirty();
    }

    // Sealing ---------------------------------------------------------------------------------

    public int sealNumber() {
        return sealNumber;
    }

    public int waitsUntil() {
        return waitsUntil;
    }

    /** Everything is to be sealed once more. Meanwhile it goes on flowing. */
    public void raiseSealNumber() {
        sealNumber++;
        markDirty();
    }

    /** Everything is to be sealed once more, and before that nothing flows. With that the job is started. */
    public synchronized void raiseAndWait() {
        sealNumber++;
        waitsUntil = sealNumber;
        settings = settings.withResealing(false);
        markDirty();
    }

    // File ------------------------------------------------------------------------------------

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        sealNumber = nbt.getInteger(SEAL_NUMBER);
        waitsUntil = nbt.getInteger(WAITS_UNTIL);
        if (nbt.getBoolean(CHOSEN)) {
            NBTTagList names = nbt.getTagList(OFF, Constants.NBT.TAG_STRING);
            String[] off = new String[names.tagCount()];
            for (int i = 0; i < off.length; i++) {
                off[i] = names.getStringTagAt(i);
            }
            settings = new WorldFlowSettings(nbt.getBoolean(PAUSED), off, nbt.getBoolean(RESEAL));
        }
    }

    @Override
    public synchronized void writeToNBT(NBTTagCompound nbt) {
        nbt.setInteger(SEAL_NUMBER, sealNumber);
        nbt.setInteger(WAITS_UNTIL, waitsUntil);
        if (settings != null) {
            NBTTagList off = new NBTTagList();
            for (String name : settings.off()) {
                off.appendTag(new NBTTagString(name));
            }
            nbt.setBoolean(CHOSEN, true);
            nbt.setBoolean(PAUSED, settings.paused);
            nbt.setTag(OFF, off);
            nbt.setBoolean(RESEAL, settings.reseal);
        }
    }
}
