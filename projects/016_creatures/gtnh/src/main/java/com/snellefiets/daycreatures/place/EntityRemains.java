package com.snellefiets.daycreatures.place;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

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

    private static final int SPECIES = 16;
    /** How much of it is still there, in percent. */
    private static final int LEFT = 17;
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

    /** As in {@link com.snellefiets.daycreatures.life.Food#CARRION}. */
    private float amount;
    private int age;

    public EntityRemains(World world) {
        super(world);
        setSize(0.5F, 0.15F);
        renderDistanceWeight = 3;
    }

    /**
     * Puts them where an animal has died.
     *
     * @param dead    no matter how small they are, not every animal leaves something behind
     * @param uneaten how much of it nobody has eaten yet, 0 to 1
     */
    public static void leave(Entity dead, Species species, float uneaten) {
        float amount = species.habits.remains * uneaten;
        int x = (int) Math.floor(dead.posX);
        int z = (int) Math.floor(dead.posZ);
        int y = ground(Wildlife.of(dead.worldObj).look, x, (int) Math.floor(dead.posY + 0.1), z);
        if (amount <= 0 || y < 0) return;
        EntityRemains remains = new EntityRemains(dead.worldObj);
        remains.fill(species, amount);
        remains.setLocationAndAngles(dead.posX, y, dead.posZ, dead.worldObj.rand.nextInt(360), 0);
        dead.worldObj.spawnEntityInWorld(remains);
    }

    /** The cell above natural ground, -1 if there is none. */
    private static int ground(BlockLook look, int x, int from, int z) {
        for (int y = from; y > Math.max(0, from - DEEPEST); y--) {
            Kind below = look.kind(x, y - 1, z);
            if (below == Kind.SOIL) {
                return look.kind(x, y, z)
                    .passable() ? y : -1;
            }
            if (!below.passable() && !below.partOfTree()) return -1;
        }
        return -1;
    }

    private void fill(Species species, float amount) {
        this.amount = amount;
        dataWatcher.updateObject(SPECIES, (byte) species.ordinal());
        showWhatIsLeft();
    }

    private void showWhatIsLeft() {
        float full = species().habits.remains;
        dataWatcher.updateObject(LEFT, (byte) Math.ceil(PERCENT * Math.min(1, amount / full)));
    }

    @Override
    protected void entityInit() {
        dataWatcher.addObject(SPECIES, (byte) 0);
        dataWatcher.addObject(LEFT, (byte) PERCENT);
    }

    /** Whose fur it is. */
    public Species species() {
        int number = dataWatcher.getWatchableObjectByte(SPECIES);
        Species[] all = Species.values();
        return number >= 0 && number < all.length ? all[number] : Species.HARE;
    }

    /** From 1, untouched, to 0. */
    public float left() {
        return (float) dataWatcher.getWatchableObjectByte(LEFT) / PERCENT;
    }

    /** @return how much somebody has got */
    public float bite() {
        float got = Math.min(BITE, amount);
        amount -= got;
        showWhatIsLeft();
        if (amount <= 0) setDead();
        return got;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        motionY = (motionY - GRAVITY) * AIR;
        moveEntity(0, motionY, 0);
        if (onGround) motionY = 0;
        if (worldObj.isRemote) return;
        if (age == 0) Wildlife.of(worldObj).leftovers.add(this);
        age++;
        if (isInWater() || handleLavaMovement()) {
            setDead();
        } else if (age > LASTS_TICKS || age % SECOND == 0 && isLonely()) {
            goToOthers();
        }
    }

    private boolean isLonely() {
        return Arrival.nearestPlayer(worldObj, posX, posZ) > Weights.AROUND;
    }

    /** Nobody shall wait for it here. */
    public void leaveWithChunk() {
        Wildlife.of(worldObj).leftovers.remove(this);
    }

    /** From here on it is only a number for those who live here and are not seen. */
    public void goToOthers() {
        if (worldObj.provider.dimensionId == 0) {
            LedgerData data = LedgerData.of(worldObj);
            data.ledger.leaveCarrion(posX, posZ, amount);
            data.markDirty();
        }
        setDead();
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setString(SAVED_SPECIES, species().name);
        tag.setFloat(SAVED_AMOUNT, amount);
        tag.setInteger(SAVED_AGE, age);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        fill(Species.of(tag.getString(SAVED_SPECIES)), tag.getFloat(SAVED_AMOUNT));
        age = tag.getInteger(SAVED_AGE);
        // It is new in this world, those that eat it have to be told again
        Wildlife.of(worldObj).leftovers.add(this);
    }
}
