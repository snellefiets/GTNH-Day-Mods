package com.snellefiets.daycreatures;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

import com.snellefiets.daycreatures.bird.BirdKind;
import com.snellefiets.daycreatures.bird.EntityBlueTit;
import com.snellefiets.daycreatures.bird.EntityCrow;
import com.snellefiets.daycreatures.bird.EntityOwl;
import com.snellefiets.daycreatures.bird.EntityRobin;
import com.snellefiets.daycreatures.client.RenderBird;
import com.snellefiets.daycreatures.client.RenderGooseFlock;
import com.snellefiets.daycreatures.client.RenderGroundAnimal;
import com.snellefiets.daycreatures.client.RenderRemains;
import com.snellefiets.daycreatures.client.RenderSquirrel;
import com.snellefiets.daycreatures.client.VoiceBox;
import com.snellefiets.daycreatures.goose.FlockRoute;
import com.snellefiets.daycreatures.goose.GooseFlock;
import com.snellefiets.daycreatures.ground.EntityDeer;
import com.snellefiets.daycreatures.ground.EntityFox;
import com.snellefiets.daycreatures.ground.EntityHare;
import com.snellefiets.daycreatures.ground.EntityHedgehog;
import com.snellefiets.daycreatures.ground.EntityMouse;
import com.snellefiets.daycreatures.ground.EntityOtter;
import com.snellefiets.daycreatures.place.EntityRemains;
import com.snellefiets.daycreatures.squirrel.EntitySquirrel;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Runs on the client only: renderers and voices. Classes from net.minecraft.client may only be used from here, they do
 * not exist on a server.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(EntitySquirrel.class, new RenderSquirrel());
        RenderingRegistry.registerEntityRenderingHandler(EntityHare.class, RenderGroundAnimal.hare());
        RenderingRegistry.registerEntityRenderingHandler(EntityMouse.class, RenderGroundAnimal.mouse());
        RenderingRegistry.registerEntityRenderingHandler(EntityHedgehog.class, RenderGroundAnimal.hedgehog());
        RenderingRegistry.registerEntityRenderingHandler(EntityDeer.class, RenderGroundAnimal.deer());
        RenderingRegistry.registerEntityRenderingHandler(EntityFox.class, RenderGroundAnimal.fox());
        RenderingRegistry.registerEntityRenderingHandler(EntityOtter.class, RenderGroundAnimal.otter());
        RenderingRegistry.registerEntityRenderingHandler(EntityRobin.class, new RenderBird(BirdKind.ROBIN));
        RenderingRegistry.registerEntityRenderingHandler(EntityBlueTit.class, new RenderBird(BirdKind.BLUE_TIT));
        RenderingRegistry.registerEntityRenderingHandler(EntityCrow.class, new RenderBird(BirdKind.CROW));
        RenderingRegistry.registerEntityRenderingHandler(EntityOwl.class, new RenderBird(BirdKind.OWL));
        RenderingRegistry.registerEntityRenderingHandler(EntityRemains.class, new RenderRemains());
        RenderingRegistry.registerEntityRenderingHandler(GooseFlock.class, new RenderGooseFlock());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        VoiceBox.register();
    }

    @Override
    public void showFlock(FlockRoute route) {
        WorldClient world = Minecraft.getMinecraft().theWorld;
        if (world != null) world.addWeatherEffect(new GooseFlock(world, route));
    }
}
