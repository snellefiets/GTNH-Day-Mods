package com.snellefiets.daycreatures.goose;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Wild geese in the sky. Only the client knows them, in the same list as lightning, so chunks do not matter. */
public final class GooseFlock extends Entity {

    /** Sky light at its brightest, the way Minecraft packs it. */
    private static final int DAYLIGHT = 15 << 20;

    private final FlockRoute route;

    public GooseFlock(World world, FlockRoute route) {
        super(world);
        this.route = route;
        noClip = true;
        setSize(1, 1);
        follow();
        lastTickPosX = prevPosX = posX;
        lastTickPosY = prevPosY = posY;
        lastTickPosZ = prevPosZ = posZ;
    }

    public FlockRoute route() {
        return route;
    }

    @Override
    protected void entityInit() {}

    @Override
    public void onUpdate() {
        lastTickPosX = prevPosX = posX;
        lastTickPosY = prevPosY = posY;
        lastTickPosZ = prevPosZ = posZ;
        follow();
        if (ticksExisted >= route.ticks()) setDead();
    }

    private void follow() {
        double[] at = route.leader(ticksExisted);
        setPosition(at[0], at[1], at[2]);
    }

    /** From 0, just setting out or about to vanish, to 1. */
    public float presence(float partialTicks, int fadeTicks) {
        float ticks = ticksExisted + partialTicks;
        return Math.max(0, Math.min(1, Math.min(ticks, route.ticks() - ticks) / fadeTicks));
    }

    @Override
    public boolean isInRangeToRender3d(double x, double y, double z) {
        return true;
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return DAYLIGHT;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {}

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {}
}
