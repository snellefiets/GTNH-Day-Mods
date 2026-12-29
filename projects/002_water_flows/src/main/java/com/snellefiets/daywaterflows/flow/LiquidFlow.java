package com.snellefiets.daywaterflows.flow;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import com.snellefiets.daywaterflows.config.FlowConfig;
import com.snellefiets.daywaterflows.config.GapsConfig;
import com.snellefiets.daywaterflows.config.PerformanceConfig;
import com.snellefiets.daywaterflows.config.SealingConfig;

import it.unimi.dsi.fastutil.ints.IntList;

/**
 * Everything that flows in the overworld. Only blocks that someone has woken are calculated, resting liquid costs
 * nothing.
 * <p>
 * Only the server thread uses this class.
 */
public final class LiquidFlow {

    private static final int OVERWORLD = 0;
    private static final double NO_PLAYER = 1e18;

    /** Only the server writes. The client also asks whether there is one. */
    private static volatile LiquidFlow current;

    public final WorldServer world;
    public final WorldFlowState state;
    /** What of it is running at the moment. */
    public final FlowSwitches switches = new FlowSwitches();
    public final FlowRules rules = new FlowRules(FlowConfig.minDifference, FlowConfig.edgeSearch, FlowConfig.dipSearch);
    public final SeepRules seepage = new SeepRules(
        rules,
        FlowConfig.minDifference,
        GapsConfig.distance,
        () -> GapsConfig.ticksPerStep);
    /** This is how long the mod may take, and how long it took. */
    public final TickClock clock = new TickClock(System::nanoTime, () -> PerformanceConfig.timeMicroseconds);
    public final LoadedChunks loaded = new LoadedChunks();
    public final NearAndFar nearAndFar = new NearAndFar(this);
    public final BlockWriter blocks;
    public final Waker waker = new Waker(this);
    public final BorderWatch borders = new BorderWatch(this);
    public final FlowRounds rounds = new FlowRounds(this);
    public final FlowCounts counts = new FlowCounts(this);
    private final ChunkStorage storage = new ChunkStorage();
    private final FlowWorld[] views;
    private ISealing sealing = ISealing.NONE;

    private LiquidFlow(WorldServer world) {
        this.world = world;
        state = WorldFlowState.of(world);
        blocks = new BlockWriter(world, loaded);
        FlowingLiquid[] all = FlowingLiquids.all();
        views = new FlowWorld[all.length];
        for (FlowingLiquid liquid : all) {
            views[liquid.index] = new FlowWorld(this, liquid);
        }
    }

    // The open world --------------------------------------------------------------------------

    /** From now on it flows here. */
    public static LiquidFlow open(WorldServer world) {
        current = new LiquidFlow(world);
        return current;
    }

    public static void close() {
        current = null;
    }

    /** {@code null} on the client, in every other dimension and in worlds that a mod only fakes. */
    public static LiquidFlow of(World world) {
        LiquidFlow flow = current;
        return flow != null && flow.world == world ? flow : null;
    }

    /** Is a world being calculated in this game right now? Not on a foreign server, that one does it itself. */
    static boolean isRunning() {
        return current != null;
    }

    /** {@code null} if no world is being calculated in this game right now. */
    static WorldFlowState state() {
        LiquidFlow flow = current;
        return flow == null ? null : flow.state;
    }

    /** Do the rules of the mod apply here? The client knows that too, it has no LiquidFlow. */
    public static boolean isHere(World world) {
        return world.isRemote ? isOverworld(world) : of(world) != null;
    }

    /** Mods that rebuild it with the same number count too. */
    public static boolean isOverworld(World world) {
        return world.provider.dimensionId == OVERWORLD;
    }

    /** Whoever seals here has a say in the flowing from now on. */
    public void sealWith(ISealing newSealing) {
        sealing = newSealing;
    }

    ISealing sealing() {
        return sealing;
    }

    // Chunks ----------------------------------------------------------------------------------

    /** With a saved chunk this comes before {@link #chunkLoaded}. */
    public void chunkRead(Chunk chunk, NBTTagCompound file) {
        storage.read(chunk, file);
    }

    public ChunkData chunkLoaded(Chunk chunk) {
        ChunkData data = storage.of(chunk);
        data.chunk = chunk;
        loaded.add(data);
        rounds.add(data);
        borders.openAround(data);
        return data;
    }

    /**
     * @return {@code null} if it was not here. Otherwise it still knows its chunk, whoever is done with it clears that
     */
    public ChunkData chunkUnloaded(Chunk chunk) {
        ChunkData gone = loaded.remove(chunk);
        if (gone != null) {
            rounds.forget(gone);
            borders.forget(gone);
        }
        return gone;
    }

    public void chunkSaved(Chunk chunk, NBTTagCompound file) {
        storage.write(chunk, file);
    }

    /**
     * The chunk is sealed, for everything that is running right now. From now on it flows here, first at these spots.
     */
    public void letFlow(ChunkData data, IntList spots) {
        switches.markReady(data);
        for (int i = 0; i < spots.size(); i++) {
            waker.wakeIfItCanFlow(data, spots.getInt(i));
        }
        borders.openAround(data);
    }

    /** {@code null} if the chunk is not loaded. Never loads one. */
    public ChunkData chunk(int chunkX, int chunkZ) {
        return loaded.at(chunkX, chunkZ);
    }

    /** Can the chunk get its turn with the sealing from now on? */
    public boolean isGenerated(ChunkData data) {
        return loaded.areGenerated(data, SealingConfig.rings);
    }

    /** Squared, in blocks. Without a player every chunk is equally far away. */
    public double toNearestPlayer(ChunkData data) {
        double smallest = NO_PLAYER;
        for (Object player : world.playerEntities) {
            double x = ((EntityPlayer) player).posX - data.chunk.xPosition * 16 - 8;
            double z = ((EntityPlayer) player).posZ - data.chunk.zPosition * 16 - 8;
            smallest = Math.min(smallest, x * x + z * z);
        }
        return smallest;
    }

    // Blocks ----------------------------------------------------------------------------------

    public FlowWorld view(FlowingLiquid liquid) {
        return views[liquid.index];
    }

    /** Would this liquid flow or seep away here if it had its turn now? Moves nothing. */
    public boolean canMove(FlowingLiquid liquid, int x, int y, int z) {
        FlowWorld view = view(liquid);
        return rules.canFlow(view, x, y, z) || seepage.canSeep(view, x, y, z);
    }

    /** {@code null} if there is none here or the chunk is not loaded. */
    public FlowingLiquid liquidAt(int x, int y, int z) {
        ChunkData data = ChunkData.hasHeight(y) ? chunk(x >> 4, z >> 4) : null;
        return data == null ? null : data.liquidAt(x & 15, y, z & 15);
    }

    /**
     * Turns the block here into something else. If liquid goes away in the process, then only because it is converted.
     */
    boolean convert(int x, int y, int z, Block replacement) {
        Block before = world.getBlock(x, y, z);
        boolean isDone = blocks.set(x, y, z, replacement);
        if (isDone) {
            hasChanged(x, y, z, before);
        }
        return isDone;
    }

    /** Sets a block as if a player had done it. Liquid gives way to it. */
    public boolean place(int x, int y, int z, Block replacement) {
        Block before = world.getBlock(x, y, z);
        if (FlowingLiquids.of(before) == null) {
            blocks.dropWashedAway(x, y, z);
        }
        boolean isDone = blocks.setLikeOthers(x, y, z, replacement);
        if (isDone) {
            hasChanged(x, y, z, before);
        }
        return isDone;
    }

    private void hasChanged(int x, int y, int z, Block before) {
        blocks.tellNeighbors(x, y, z, before);
        waker.wakeAround(x, y, z);
    }

    /**
     * This liquid is completely gone here. For every other one it was a wall, and now there may be an edge here.
     */
    void liquidGone(FlowingLiquid liquid, int x, int y, int z) {
        for (FlowWorld other : views) {
            if (other != view(liquid)) {
                rules.wallGone(other, x, y, z);
            }
        }
    }
}
