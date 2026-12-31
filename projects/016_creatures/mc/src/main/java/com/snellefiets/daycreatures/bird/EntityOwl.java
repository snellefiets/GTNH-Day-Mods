package com.snellefiets.daycreatures.bird;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;
import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Temperament;
import com.snellefiets.daycreatures.place.Hunters.Hunter;

/** An owl. It sleeps in a crown by day and hunts mice at night, without a sound. */
public class EntityOwl extends EntityWinged implements Hunter, BirdLife.Settled {

    /** Is there a mouse in its claws? */
    private static final EntityDataAccessor<Byte> CATCH = SynchedEntityData
        .defineId(EntityOwl.class, EntityDataSerializers.BYTE);

    private final OwlMind mind = new OwlMind(this);
    private final BirdLife life = new BirdLife(this, Species.OWL);

    public EntityOwl(Level world) {
        super(DayCreaturesEntities.OWL, world, BirdKind.OWL);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(CATCH, (byte) 0);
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
        return entityData.get(CATCH) != 0;
    }

    void pickUpMouse() {
        entityData.set(CATCH, (byte) 1);
    }

    void swallowMouse() {
        entityData.set(CATCH, (byte) 0);
    }

    // As a hunter --------------------------------------------------------------------------------

    @Override
    public boolean isHardToSee() {
        return pose() != BirdPose.FLY;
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
    boolean isFleeing() {
        return mind.isFleeing();
    }

    @Override
    void frighten(Entity by) {
        mind.frighten(by);
    }

    // Every tick --------------------------------------------------------------------------------

    @Override
    public void aiStep() {
        if (!level().isClientSide()) life.tick();
        super.aiStep();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        mind.tick();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) frighten(source.getEntity());
        return hurt;
    }

    @Override
    protected void dropFewItems(ServerLevel level, boolean byPlayer) {
        if (byPlayer && dice().nextBoolean()) spawnAtLocation(level, Items.FEATHER);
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
        return pose() == BirdPose.SLEEP;
    }

    @Override
    public AnimalLife another() {
        return new EntityOwl(level()).life();
    }

    @Override
    public void moves() {
        mind.moves();
    }

    @Override
    protected void save(CompoundTag tag) {
        life.write(tag);
        mind.nature()
            .write(tag);
    }

    @Override
    protected void load(CompoundTag tag) {
        life.read(tag);
        mind.nature()
            .read(tag);
    }
}
