package com.snellefiets.daylightball;

import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The light ball in the world: a dropped item that never expires and is only harmed by heat. Minecraft does the
 * falling, stacking, picking up and saving. Angelica makes the light, see {@link ItemLightBall}.
 */
public class EntityLightBall extends EntityItem {

    /** Angelica draws dropped items up to 32 blocks. Times four, so that you see the ball deep down in a shaft. */
    private static final double RENDER_DISTANCE_FACTOR = 4.0;
    /** Full sky light and block light, packed the way Minecraft does it. */
    private static final int FULL_BRIGHT = 0xF000F0;
    /** One second, otherwise you catch your own ball again right away. */
    private static final int PICKUP_DELAY_AFTER_THROW = 20;

    /** Minecraft needs this for loading and for the client. */
    public EntityLightBall(World world) {
        super(world);
        renderDistanceWeight = RENDER_DISTANCE_FACTOR;
    }

    private EntityLightBall(World world, double x, double y, double z, ItemStack stack) {
        super(world, x, y, z, stack);
        renderDistanceWeight = RENDER_DISTANCE_FACTOR;
    }

    /** Thrown from the hand in the direction the player looks. */
    static EntityLightBall thrown(EntityPlayer player, ItemStack stack) {
        Throw flight = new Throw(
            player.posX,
            player.posY + player.getEyeHeight(),
            player.posZ,
            player.rotationYaw,
            player.rotationPitch);
        EntityLightBall ball = new EntityLightBall(player.worldObj, flight.startX, flight.startY, flight.startZ, stack);
        ball.motionX = flight.speedX;
        ball.motionY = flight.speedY;
        ball.motionZ = flight.speedZ;
        ball.delayBeforeCanPickup = PICKUP_DELAY_AFTER_THROW;
        ball.setThrower(player.getCommandSenderName());
        return ball;
    }

    /** Replaces an ordinary dropped item, for example one dropped with Q or from a broken chest. */
    static EntityLightBall insteadOf(EntityItem dropped, ItemStack stack) {
        EntityLightBall ball = new EntityLightBall(dropped.worldObj, dropped.posX, dropped.posY, dropped.posZ, stack);
        ball.motionX = dropped.motionX;
        ball.motionY = dropped.motionY;
        ball.motionZ = dropped.motionZ;
        ball.delayBeforeCanPickup = dropped.delayBeforeCanPickup;
        ball.setThrower(dropped.func_145800_j());
        ball.setOwner(dropped.func_145798_i());
        return ball;
    }

    /** Minecraft 1.7.10 has no readable name for this. */
    private void setThrower(String playerName) {
        func_145799_b(playerName);
    }

    /** Minecraft 1.7.10 has no readable name for this. */
    private void setOwner(String playerName) {
        func_145797_a(playerName);
    }

    @Override
    public void onUpdate() {
        if (isInLiquid()) motionY = Sinking.speedInLiquid(motionY);
        if (!worldObj.isRemote) age = EndlessAge.startOverInTime(age);
        if (worldObj.isRemote && super.isInsideOfMaterial(Material.water)) {
            UnderwaterGlow.during(super::onUpdate);
        } else {
            super.onUpdate();
        }
    }

    private boolean isInLiquid() {
        return worldObj
            .getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))
            .getMaterial()
            .isLiquid();
    }

    /** The glass does not withstand lava and fire. Cactus, explosion and everything else do nothing to it. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source.isFireDamage() && super.attackEntityFrom(source, amount);
    }

    /** See {@link UnderwaterGlow}. The server always gets the truth. */
    @Override
    public boolean isInsideOfMaterial(Material material) {
        if (worldObj.isRemote && material == Material.water && UnderwaterGlow.isActive()) return false;
        return super.isInsideOfMaterial(material);
    }

    /** The ball itself is always bright. */
    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partialTick) {
        return FULL_BRIGHT;
    }
}
