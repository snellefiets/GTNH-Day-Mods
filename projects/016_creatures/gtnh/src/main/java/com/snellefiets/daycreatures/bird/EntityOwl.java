package com.snellefiets.daycreatures.bird;

import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Temperament;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.place.Hunters.Hunter;

/** An owl. It sleeps in a crown by day and hunts mice at night, without a sound. */
public class EntityOwl extends EntityWinged implements Hunter, BirdLife.Settled {

    /** Is there a mouse in its claws? */
    private static final int CATCH = 18;

    private final OwlMind mind = new OwlMind(this);
    private final BirdLife life = new BirdLife(this, Species.OWL);

    public EntityOwl(World world) {
        super(world, BirdKind.OWL);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(CATCH, (byte) 0);
    }

    public OwlMind mind() {
        return mind;
    }

    /** How the others see it. */
    @Override
    public Member member() {
        return mind.member();
    }

    @Override
    public Species species() {
        return Species.OWL;
    }

    @Override
    public BirdLife life() {
        return life;
    }

    public boolean carriesMouse() {
        return dataWatcher.getWatchableObjectByte(CATCH) != 0;
    }

    void pickUpMouse() {
        dataWatcher.updateObject(CATCH, (byte) 1);
    }

    void swallowMouse() {
        dataWatcher.updateObject(CATCH, (byte) 0);
    }

    // As a hunter --------------------------------------------------------------------------------

    @Override
    public boolean isHardToSee() {
        return getPose() != BirdPose.FLY;
    }

    @Override
    public boolean isSilent() {
        return true;
    }

    /** As long as it only sits up there nobody minds. */
    @Override
    public boolean isAfter(Species prey) {
        return prey == Species.MOUSE && mind.isSwooping();
    }

    @Override
    public String doing() {
        return mind.isSwooping() ? Order.Kind.HUNT.doing : super.doing();
    }

    @Override
    boolean isFleeing() {
        return mind.isFleeing();
    }

    @Override
    void frighten(Entity by) {
        mind.frighten(by);
    }

    // Every tick --------------------------------------------------------------------------------

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) life.tick();
        super.onLivingUpdate();
    }

    @Override
    void act() {
        mind.tick();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !worldObj.isRemote) frighten(source.getEntity());
        return hurt;
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        if (byPlayer && rand.nextBoolean()) dropItem(Items.feather, 1);
    }

    // Its life ----------------------------------------------------------------------------------

    @Override
    public Temperament temperament() {
        return mind.nature()
            .temperament();
    }

    @Override
    public void setTemperament(Temperament temperament) {
        mind.nature()
            .setTemperament(temperament);
    }

    @Override
    public boolean isAsleep() {
        return getPose() == BirdPose.SLEEP;
    }

    @Override
    public AnimalLife another() {
        return new EntityOwl(worldObj).life();
    }

    @Override
    public void moves() {
        mind.moves();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        life.write(tag);
        mind.nature()
            .write(tag);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        life.read(tag);
        mind.nature()
            .read(tag);
    }
}
