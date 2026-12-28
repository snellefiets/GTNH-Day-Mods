package com.snellefiets.daywaterflows.pump;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.world.BlockEvent;

import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.config.PumpConfig;
import com.snellefiets.daywaterflows.flow.BucketFilling;
import com.snellefiets.daywaterflows.flow.CallStack;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.ExtraFeature;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/**
 * The pump of GregTech deletes partial blocks without getting anything for it. But before each block it asks whether it
 * may break it, and only then reads how full it is. In between, the mod gathers here what is all around. If that is not
 * enough for a full block, the pump gets a no.
 * <p>
 * Nothing changes in GregTech itself.
 */
public final class PumpFeeder {

    private static final Set<String> NAMES = new HashSet<>(Arrays.asList(PumpConfig.machines));

    private final LiquidFlow flow;
    /** Forgets a pump by itself as soon as it no longer exists. */
    private final Map<TileEntity, PumpRule> pumps = new WeakHashMap<>();
    /** These have already asked in this tick. */
    private final Set<TileEntity> checked = new HashSet<>();
    /** And these of them for the block below their pipe. */
    private final List<IGregTechTileEntity> atBottom = new ArrayList<>();

    PumpFeeder(LiquidFlow flow) {
        this.flow = flow;
    }

    boolean isFor(World world) {
        return flow.world == world;
    }

    /** If the pump has another name after an update, the log should say so. The game starts anyway. */
    public static void checkNames() {
        for (String name : NAMES) {
            try {
                Class.forName(name, false, PumpFeeder.class.getClassLoader());
            } catch (ClassNotFoundException | LinkageError e) {
                DayWaterFlows.LOG.warn("Config pump.machines: there is no class {}", name);
            }
        }
    }

    /** Someone wants to break a block here. Almost always it is not a pump. */
    void ask(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        if (!(player instanceof FakePlayer)) {
            return;
        }
        FlowingLiquid liquid = FlowingLiquids.of(event.block);
        // The pump places its helper on itself before every question
        int pumpX = MathHelper.floor_double(player.posX);
        int pumpY = MathHelper.floor_double(player.posY);
        int pumpZ = MathHelper.floor_double(player.posZ);
        boolean inPipe = event.x == pumpX && event.z == pumpZ && event.y < pumpY;
        if (liquid == null && !inPipe || !ExtraFeature.PUMP.isRunning()) {
            return;
        }
        IGregTechTileEntity pump = pump(pumpX, pumpY, pumpZ);
        if (pump == null || !isAsking((TileEntity) pump)) {
            return;
        }
        PumpRule rule = pumps.get((TileEntity) pump);
        if (liquid != null && mayRunHere(liquid, event.x, event.z)) {
            if (rule == null) {
                rule = new PumpRule();
                pumps.put((TileEntity) pump, rule);
            }
            if (!allows(rule, liquid, event.x, event.y, event.z, inPipe)) {
                event.setCanceled(true);
            }
        }
        // A pump that only gets oil or lava is none of the mod's business
        if (inPipe && rule != null && !atBottom.contains(pump)) {
            atBottom.add(pump);
        }
    }

    /** {@code null} if there is no pump here. */
    private IGregTechTileEntity pump(int x, int y, int z) {
        if (flow.chunk(x >> 4, z >> 4) == null
            || !(flow.world.getTileEntity(x, y, z) instanceof IGregTechTileEntity pump)) {
            return null;
        }
        IMetaTileEntity inside = pump.getMetaTileEntity();
        if (inside == null || !NAMES.contains(
            inside.getClass()
                .getName())) {
            return null;
        }
        return pump;
    }

    /** The look into the call stack is expensive, and one round asks for thousands of blocks. So only once per tick. */
    private boolean isAsking(TileEntity pump) {
        if (!checked.contains(pump) && CallStack.contains(NAMES)) {
            checked.add(pump);
        }
        return checked.contains(pump);
    }

    private boolean mayRunHere(FlowingLiquid liquid, int x, int z) {
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        return data != null && data.isReady(liquid) && flow.switches.isRunning(liquid);
    }

    /** @return {@code false} if the pump should leave this block standing */
    private boolean allows(PumpRule rule, FlowingLiquid liquid, int x, int y, int z, boolean inPipe) {
        FlowWorld view = flow.view(liquid);
        if (view.level(x, y, z) == IRuleWorld.FULL) {
            // Otherwise it takes falling water from another mod for partial and gets nothing for it
            view.calm(x, y, z);
            rule.gotBucket();
            return true;
        }
        return rule.fillUp(() -> fillUp(view, x, y, z), inPipe, PumpConfig.blocksPerTick);
    }

    /** Only from right beside it. Further out it still comes by itself. */
    private boolean fillUp(FlowWorld view, int x, int y, int z) {
        BucketFilling filling = BucketFilling.begin(view, x, y, z, 0);
        if (filling == null) {
            return false;
        }
        filling.wake(flow.rules);
        // If the pump does not take it after all, it flows apart again
        flow.waker.wake(x, y, z);
        return true;
    }

    /**
     * If its pipe is at the bottom and nothing is full anymore, the pump switches itself off. Afterwards it pulls in
     * its pipe, but only from the next tick on. If it is running again by then, the pipe stays down. This has to come
     * before the players' clicks: a pump that someone else switches off stays off.
     */
    void tickEnd() {
        if (checked.isEmpty()) {
            return;
        }
        for (IGregTechTileEntity pump : atBottom) {
            if (!pump.isAllowedToWork() && !pump.isDead()) {
                switchedOff(pump);
            }
        }
        atBottom.clear();
        for (TileEntity pump : checked) {
            PumpRule rule = pumps.get(pump);
            if (rule != null) {
                rule.tickEnd();
            }
        }
        checked.clear();
    }

    private void switchedOff(IGregTechTileEntity pump) {
        PumpRule rule = pumps.get((TileEntity) pump);
        if (rule.switchedOff()) {
            pump.enableWorking();
        } else {
            pumps.remove((TileEntity) pump);
        }
    }
}
