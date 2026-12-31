package com.snellefiets.daycreatures.bird;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.mind.Member;

/** A bird that travels in a troop. {@link BirdMind} thinks for it. */
public abstract class EntityBird extends EntityWinged {

    /** The position of a walking crow comes rarely, it is spread over so many ticks. */
    private static final int STRIDE_TICKS = 6;

    private final BirdMind mind;

    protected EntityBird(World world, BirdKind kind) {
        super(world, kind);
        mind = new BirdMind(this);
    }

    public BirdMind mind() {
        return mind;
    }

    /** How the others see it. */
    @Override
    public Member member() {
        return mind.member();
    }

    @Override
    boolean isFleeing() {
        return mind.isFleeing();
    }

    @Override
    void frighten(Entity by) {
        mind.frighten(by);
    }

    @Override
    void act() {
        mind.tick();
        rotationYawHead = rotationYaw;
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int ticks) {
        boolean walks = kind.isCrow() && getPose() == BirdPose.GROUND;
        super.setPositionAndRotation2(x, y, z, yaw, pitch, walks ? STRIDE_TICKS : ticks);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !worldObj.isRemote) frighten(source.getEntity());
        return hurt;
    }

    /** It is out of sight, and nobody will miss it. */
    void vanish() {
        setDead();
    }

    // Saving -----------------------------------------------------------------------------------

    /** Most wild birds only pass through, they leave nothing behind in the world. */
    protected boolean isPartOfTheWorld() {
        return !isWild();
    }

    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return isPartOfTheWorld() && super.writeToNBTOptional(tag);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        mind.nature()
            .write(tag);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        mind.nature()
            .read(tag);
    }
}
