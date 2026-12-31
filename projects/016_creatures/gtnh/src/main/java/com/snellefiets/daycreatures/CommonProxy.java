package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.snellefiets.daycreatures.arrive.WorldTicker;
import com.snellefiets.daycreatures.bird.BirdTicker;
import com.snellefiets.daycreatures.control.CreaturesPart;
import com.snellefiets.daycreatures.goose.FlockRoute;
import com.snellefiets.daycreatures.goose.WildGeese;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daylib.api.TickDay;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Runs on both client and server. */
public class CommonProxy {

    /** Reads the config, then registers the creatures and their spawn eggs. */
    public void preInit(FMLPreInitializationEvent event) {
        DayCreatures.LOG.info("{} {}", DayCreatures.MOD_NAME, Tags.VERSION);
        try {
            DayCreaturesConfig.register();
        } catch (ConfigException error) {
            throw new IllegalStateException("config/daycreatures.cfg", error);
        }
        DayCreaturesEntities.register();
        DayCreaturesItems.register();
    }

    /** What runs in the world every tick, and what happens on every Tick Day. */
    public void init(FMLInitializationEvent event) {
        WorldTicker.register();
        BirdTicker.register();
        WildGeese.register();
        TickDay.register(DayCreatures.MOD_ID, new LifeTask());
        CreaturesPart.register();
    }

    /** Wild geese pass by. Only a client can show them. */
    public void showFlock(FlockRoute route) {}
}
