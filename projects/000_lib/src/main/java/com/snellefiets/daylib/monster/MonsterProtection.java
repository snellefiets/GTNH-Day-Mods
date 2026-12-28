package com.snellefiets.daylib.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.ZombieEvent;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Everything other mods do to monsters and must not do to ours. */
public final class MonsterProtection {

    /** Saved with the monster. */
    private static final String NBT_PROTECTED = "daylib:protected";

    /** Thaumcraft turns some monsters into champions when they appear. Not those it has already looked at. */
    private static final String CHAMPION = "tc.mobmod";
    private static final double NO_CHAMPION = -1;

    /** Where Battlegear keeps the kind of arrow, and what stands for the usual ones. */
    private static final int BATTLEGEAR_ARROWS = 25;
    private static final Byte PLAIN_ARROWS = (byte) -1;

    private MonsterProtection() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new MonsterProtection());
    }

    public static void mark(EntityLiving monster) {
        monster.getEntityData()
            .setBoolean(NBT_PROTECTED, true);
        // Never disappears. It is also how other mods know they must not replace it
        monster.func_110163_bv();
        IAttributeInstance champion = monster.getAttributeMap()
            .getAttributeInstanceByName(CHAMPION);
        if (champion != null) champion.setBaseValue(NO_CHAMPION);
    }

    private static boolean isMarked(Entity entity) {
        return entity.getEntityData()
            .getBoolean(NBT_PROTECTED);
    }

    /**
     * Mine & Blade Battlegear gives some skeletons special arrows each time they appear, and one kind explodes. Last of
     * all, it has had its turn by then.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onJoin(EntityJoinWorldEvent event) {
        if (event.world.isRemote || !(event.entity instanceof EntitySkeleton) || !isMarked(event.entity)) return;
        if (!Loader.isModLoaded("battlegear2")) return;
        event.entity.getDataWatcher()
            .updateObject(BATTLEGEAR_ARROWS, PLAIN_ARROWS);
    }

    /** On hard, zombies call others. */
    @SubscribeEvent
    public void onCallForHelp(ZombieEvent.SummonAidEvent event) {
        if (event.entity instanceof EntityZombie && isMarked(event.entity)) event.setResult(Event.Result.DENY);
    }
}
