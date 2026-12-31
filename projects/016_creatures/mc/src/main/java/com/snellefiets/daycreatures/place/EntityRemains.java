package com.snellefiets.daycreatures.place;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.snellefiets.daycreatures.DayCreaturesEntities;
import com.snellefiets.daycreatures.life.LedgerData;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** What is left of a dead animal: a tuft of fur and a few small bones. It is in nobody's way. */
public class EntityRemains extends Entity {

    // Names in the saved world, they must never change
    private static final String SAVED_SPECIES = "Kind";
    private static final String SAVED_AMOUNT = "Amount";
    private static final String SAVED_AGE = "Age";

    private static final EntityDataAccessor<Byte> SPECIES = SynchedEntityData
        .defineId(EntityRemains.class, EntityDataSerializers.BYTE);
    /** How much of it is still there, in percent. */
    private static final EntityDataAccessor<Byte> LEFT = SynchedEntityData
        .defineId(EntityRemains.class, EntityDataSerializers.BYTE);
    private static final int PERCENT = 100;
    /** After ten minutes it is gone. */
    private static final int LASTS_TICKS = 10 * 60 * 20;
    private static final int SECOND = 20;
    /** So much one bite takes away. */
    private static final float BITE = 0.0125F;
    /** So deep below a dead animal the ground may be, in blocks. A squirrel dies in its crown. */
    private static final int DEEPEST = 40;
    private static final double GRAVITY = 0.04;
    private static final double AIR = 0.98;

    public static final float WIDTH = 0.5F;
    public static final float HEIGHT = 0.15F;
    /** So far away one still sees it, in blocks. */
    private static final double VISIBLE = 64;

    /** As in {@link com.snellefiets.daycreatures.life.Food#CARRION}. */
    private float amount;
    private int age;
    /** It is about to be taken out of the world, and must not be saved any more. */
    boolean isLeaving;

    public EntityRemains(Level world) {
        super(DayCreaturesEntities.REMAINS, world);
    }

    /**
     * Puts them where an animal has died.
     *
     * @param dead    no matter how small they are, not every animal leaves something behind
     * @param uneaten how much of it nobody has eaten yet, 0 to 1
     */
    public static void leave(Entity dead, Species species, float uneaten) {
        float amount = species.habits.remains * uneaten;
        int x = (int) Math.floor(dead.getX());
        int z = (int) Math.floor(dead.getZ());
        int y = ground(Wildlife.of(dead.level()).look, x, (int) Math.floor(dead.getY() + 0.1), z);
        if (amount <= 0 || y < BlockLook.BOTTOM) return;
        EntityRemains remains = new EntityRemains(dead.level());
        remains.fill(species, amount);
        remains.snapTo(dead.getX(), y, dead.getZ(), Wildlife.of(dead.level()).random.nextInt(360), 0);
        dead.level()
            .addFreshEntity(remains);
    }

    /** The cell above natural ground, {@link BlockLook#NOWHERE} if there is none. */
    private static int ground(BlockLook look, int x, int from, int z) {
        for (int y = from; y > Math.max(BlockLook.BOTTOM, from - DEEPEST); y--) {
            Kind below = look.kind(x, y - 1, z);
            if (below == Kind.SOIL) {
                return look.kind(x, y, z)
                    .passable() ? y : BlockLook.NOWHERE;
            }
            if (!below.passable() && !below.partOfTree()) return BlockLook.NOWHERE;
        }
        return BlockLook.NOWHERE;
    }

    private void fill(Species species, float amount) {
        this.amount = amount;
        entityData.set(SPECIES, (byte) species.ordinal());
        showWhatIsLeft();
    }

    private void showWhatIsLeft() {
        float full = species().habits.remains;
        entityData.set(LEFT, (byte) Math.ceil(PERCENT * Math.min(1, amount / full)));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        data.define(SPECIES, (byte) 0);
        data.define(LEFT, (byte) PERCENT);
    }

    /** Whose fur it is. */
    public Species species() {
        int number = entityData.get(SPECIES);
        Species[] all = Species.values();
        return number >= 0 && number < all.length ? all[number] : Species.HARE;
    }

    /** From 1, untouched, to 0. */
    public float left() {
        return (float) entityData.get(LEFT) / PERCENT;
    }

    /** @return how much somebody has got */
    public float bite() {
        float got = Math.min(BITE, amount);
        amount -= got;
        showWhatIsLeft();
        if (amount <= 0) discard();
        return got;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            getInterpolation().interpolate();
            return;
        }
        double falls = onGround() ? 0 : getDeltaMovement().y;
        setDeltaMovement(0, (falls - GRAVITY) * AIR, 0);
        move(MoverType.SELF, getDeltaMovement());
        if (age == 0) Wildlife.of(level()).leftovers.add(this);
        age++;
        if (isInWater() || isInLava()) {
            discard();
        } else if (age > LASTS_TICKS || age % SECOND == 0 && isLonely()) {
            goToOthers();
        }
    }

    private boolean isLonely() {
        return Arrival.nearestPlayer(level(), getX(), getZ()) > Weights.AROUND;
    }

    public void goToOthers() {
        becomeANumber();
        discard();
    }

    /** Its chunk goes to sleep. */
    public void leaveWithChunk() {
        becomeANumber();
        isLeaving = true;
    }

    /** From here on it is only a number for those who live here and are not seen. */
    private void becomeANumber() {
        if (level().dimension() == Level.OVERWORLD) {
            LedgerData data = LedgerData.of(level());
            data.ledger.leaveCarrion(getX(), getZ(), amount);
            data.setDirty();
        }
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return SteppedInterpolationHandler.create(this);
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < VISIBLE * VISIBLE;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return !isLeaving && super.shouldBeSaved();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putString(SAVED_SPECIES, species().name);
        output.putFloat(SAVED_AMOUNT, amount);
        output.putInt(SAVED_AGE, age);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        fill(Species.of(input.getStringOr(SAVED_SPECIES, "")), input.getFloatOr(SAVED_AMOUNT, 0));
        age = input.getIntOr(SAVED_AGE, 0);
        // It is new in this world, those that eat it have to be told again
        Wildlife.of(level()).leftovers.add(this);
    }
}
