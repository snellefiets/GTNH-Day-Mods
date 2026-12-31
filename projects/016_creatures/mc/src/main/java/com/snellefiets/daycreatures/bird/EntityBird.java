package com.snellefiets.daycreatures.bird;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.mind.Member;

/** A bird that travels in a troop. {@link BirdMind} thinks for it. */
public abstract class EntityBird extends EntityWinged {

    private final BirdMind mind;

    protected EntityBird(EntityType<? extends EntityBird> type, Level world, BirdKind kind) {
        super(type, world, kind);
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
    protected void customServerAiStep(ServerLevel level) {
        mind.tick();
        yHeadRot = getYRot();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) frighten(source.getEntity());
        return hurt;
    }

    /** It is out of sight, and nobody will miss it. */
    void vanish() {
        discard();
    }

    // Saving -----------------------------------------------------------------------------------

    /** Most wild birds only pass through, they leave nothing behind in the world. */
    protected boolean isPartOfTheWorld() {
        return !isWild();
    }

    @Override
    public boolean shouldBeSaved() {
        return isPartOfTheWorld() && super.shouldBeSaved();
    }

    @Override
    protected void save(CompoundTag tag) {
        mind.nature()
            .write(tag);
    }

    @Override
    protected void load(CompoundTag tag) {
        mind.nature()
            .read(tag);
    }
}
