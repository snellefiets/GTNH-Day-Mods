package com.snellefiets.daywaterflows.compat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.minecart.MinecartUpdateEvent;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.flow.CallStack;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The carts of Steve's Carts only place rails in air, and even that only if there is no liquid one block further. So
 * water is like air for them, and only when they ask themselves: what Minecraft checks next to it after drilling also
 * runs in their tick and has to see the real water.
 */
public final class DrillCarts {

    private static final String CART = "vswe.stevescarts.Carts.MinecartModular";
    private static final String MODULES = "vswe.stevescarts.Modules.";
    /** The question for free room is in here, for all modules. */
    private static final String BASE_MODULE = MODULES + "ModuleBase";
    /** Railer and bridge builder check the room for a rail through this. */
    private static final Set<String> TRACK_ROOM = Collections.singleton(MODULES + "Workers.ModuleWorker");
    private static final Set<String> DRILL = Collections.singleton(MODULES + "Workers.Tools.ModuleDrill");
    private static final String LIQUID_SENSORS = MODULES + "Addons.ModuleLiquidSensors";
    /** "Liquid Cleaner" */
    private static final Set<String> DRAINER = Collections.singleton(MODULES + "Workers.ModuleLiquidDrainer");
    private static final Set<String> NEEDS_ROOM = new HashSet<>(
        Arrays.asList(MODULES + "Workers.ModuleWorker", MODULES + "Workers.Tools.ModuleDrill"));

    /**
     * Its modules have their turn right now. Otherwise null. Belongs to the server, the client calculates in its own
     * thread at the same time.
     */
    private static Entity cart;
    private static boolean hasWarned;

    /** Forge reports every minecart shortly before its modules work. */
    @SubscribeEvent
    public void onMinecart(MinecartUpdateEvent event) {
        Entity minecart = event.minecart;
        if (!minecart.worldObj.isRemote) {
            cart = minecart.getClass()
                .getName()
                .equals(CART) ? minecart : null;
        }
    }

    /** Here an entity is done with its tick. */
    public static void done(World world) {
        if (!world.isRemote) {
            cart = null;
        }
    }

    /** Cheap: Minecraft asks this for every block that someone looks at. */
    public static boolean isActing(World world) {
        Entity current = cart;
        return current != null && current.worldObj == world;
    }

    /** Is a cart asking right now whether there is room here, for example for a rail? */
    public static boolean isFree(World world, Block block) {
        return isActing(world) && flows(world, block)
            && CallStack.isDirect(World.class, BASE_MODULE, NEEDS_ROOM)
            && !avoidsLiquid();
    }

    /** @return what the cart sees one block further. If there is liquid, it places no rail and turns around */
    public static Block sees(World world, Block block) {
        return flows(world, block) && CallStack.isDirect(World.class, null, TRACK_ROOM) && !avoidsLiquid() ? Blocks.air
            : block;
    }

    /**
     * Whoever installs "Liquid Sensors" wants to stop in front of liquid. On its own the module only holds up the
     * drill, and the railer would lay the track into the water, across the step that was left standing.
     */
    private static boolean avoidsLiquid() {
        try {
            for (Object cartModule : (Collection<?>) cart.getClass()
                .getMethod("getModules")
                .invoke(cart)) {
                if (cartModule.getClass()
                    .getName()
                    .equals(LIQUID_SENSORS)) {
                    return true;
                }
            }
            return false;
        } catch (ReflectiveOperationException | ClassCastException e) {
            warnOnce(e);
            // Then it stays as it is without the mod
            return true;
        }
    }

    private static void warnOnce(Exception cause) {
        if (!hasWarned) {
            hasWarned = true;
            DayWaterFlows.LOG
                .warn("Cannot read the modules of a cart of Steve's Carts, it treats water as usual", cause);
        }
    }

    /** The drill leaves water alone, creosote it breaks like stone. It leaves standing what is unbreakable. */
    public static boolean isUnbreakable(World world, Block block) {
        return isActing(world) && flows(world, block) && CallStack.isDirect(BlockFluidBase.class, null, DRILL);
    }

    /**
     * The Liquid Cleaner lets Forge drain before it even knows whether it fits into the tank, and Forge does not give
     * out partial blocks at all. With this answer it treats creosote like water: it checks whether a whole block fits,
     * and then deletes it itself.
     *
     * @return null if someone else asks
     */
    public static FluidStack forDrainer(World world, Block block) {
        if (!isActing(world) || !flows(world, block) || !CallStack.isDirect(BlockFluidClassic.class, null, DRAINER)) {
            return null;
        }
        Fluid fluid = fluid(FlowingLiquids.of(block));
        return fluid == null ? null : new FluidStack(fluid, FluidContainerRegistry.BUCKET_VOLUME);
    }

    /**
     * A partial block is gone. If it was the Liquid Cleaner, exactly its contents go into the tank. Full blocks it
     * fills in itself, about partial ones it knows nothing.
     *
     * @return whether everything is in the tank
     */
    public static boolean takesIn(World world, FlowingLiquid liquid, int steps) {
        if (!isActing(world) || !(cart instanceof IFluidHandler) || !CallStack.contains(DRAINER)) {
            return false;
        }
        Fluid fluid = fluid(liquid);
        if (fluid == null) {
            return false;
        }
        IFluidHandler tank = (IFluidHandler) cart;
        FluidStack contents = new FluidStack(fluid, steps * FluidContainerRegistry.BUCKET_VOLUME / IRuleWorld.FULL);
        if (tank.fill(ForgeDirection.UNKNOWN, contents.copy(), false) != contents.amount) {
            return false;
        }
        tank.fill(ForgeDirection.UNKNOWN, contents, true);
        return true;
    }

    private static boolean flows(World world, Block block) {
        return FlowingLiquids.of(block) != null && LiquidFlow.of(world) != null;
    }

    private static Fluid fluid(FlowingLiquid liquid) {
        return liquid == null ? null : FluidRegistry.getFluid(liquid.name);
    }
}
