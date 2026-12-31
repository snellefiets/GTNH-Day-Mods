package com.snellefiets.daycreatures.control;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.order.Reports;
import com.snellefiets.daycreatures.order.Steerable;
import com.snellefiets.daylib.api.control.WorldControl;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Follows all animals as long as somebody wants to know what they do. Otherwise it does nothing. */
public final class Observer {

    private static final int TICKS = 10;

    private final Map<Entity, Watched> animals = new WeakHashMap<>();

    void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    /** What it has done lately. */
    Watched watched(Entity animal) {
        return animals.computeIfAbsent(animal, one -> new Watched());
    }

    @SubscribeEvent
    public void onTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || world.isRemote || world.getTotalWorldTime() % TICKS != 0) return;
        if (!WorldControl.isWatched()) {
            animals.clear();
            return;
        }
        // Whoever hears of it may put a new animal into the world
        for (Object o : world.loadedEntityList.toArray()) {
            if (o instanceof Steerable && !((Entity) o).isDead) look((Entity & Steerable) o);
        }
    }

    private <T extends Entity & Steerable> void look(T animal) {
        watched(animal).look(animal);
    }

    /** Those that came with a command are gone when nobody steers any more, also if they were not loaded then. */
    @SubscribeEvent
    public void onLoad(EntityJoinWorldEvent event) {
        boolean isLeftBehind = event.entity instanceof EntitySmallAnimal animal && animal.isGuest();
        if (!event.world.isRemote && isLeftBehind && !WorldControl.isWatched()) event.entity.setDead();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onHurt(LivingHurtEvent event) {
        if (event.entity.worldObj.isRemote || !(event.entity instanceof Steerable) || event.ammount <= 0) return;
        Reports.hurt(event.entity, cause(event.source), event.ammount);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        if (event.entity.worldObj.isRemote || !(event.entity instanceof Steerable)) return;
        Reports.died(event.entity, "killed by " + cause(event.source));
    }

    private static String cause(DamageSource source) {
        Entity by = source.getEntity();
        return by == null ? source.getDamageType() : Reports.nameOf(by);
    }
}
